/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * SPD Koop
 * Copyright (C) 2026 ceddie
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.coop.net;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.StateTree;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * The messages of an online game on top of the UDP connection (NetLink).
 *
 * Messages are bundles in the compact binary form of StateTree. Strings are numbered per session, so
 * keys and class names are only sent once. Game states go through StateSync.
 * Received messages are handed to the game in update(), which runs on the render thread.
 */
public class NetSession {

	public static final String TYPE = "t";

	//internal messages which are created locally when the connection changes
	public static final String CONNECTED    = "_connected";    //a new session started, the client says hello
	public static final String DEGRADED     = "_degraded";     //nothing received for a few seconds
	public static final String RESTORED     = "_restored";     //packets arrive again
	public static final String DISCONNECTED = "_disconnected"; //nothing received for a long time or partner left
	public static final String REJECTED     = "_rejected";     //the host refused the connection, see "reason"

	//kinds of messages on the reliable channel
	static final int K_MESSAGE = 1;
	static final int K_STATE   = 2;
	//and on the unreliable one
	static final int K_EVENT   = 3;

	public interface Handler {
		void onMessage( Channel from, Bundle msg );
		void onState( StateSync.Update update );
	}

	private static Handler handler;

	private static NetLink link;

	/** One session with another device: the host has one with each player, a client only one with the host. */
	public static class Channel {

		private final NetLink link;
		public final int id;

		//encoding and the string table must follow the order of the reliable channel
		private final Object lock = new Object();
		private final StateTree.StringTable sendTable = new StateTree.StringTable();
		private final StateTree.StringTable recvTable = new StateTree.StringTable();
		final StateSync states = new StateSync( this );

		private NetLink.State state = NetLink.State.CONNECTED;

		private Channel( NetLink link, int id ){
			this.link = link;
			this.id = id;
		}

		//reliable and ordered
		public void send( Bundle msg ){
			synchronized (lock){
				StateTree.Writer w = new StateTree.Writer(sendTable);
				w.writeByte(K_MESSAGE);
				StateTree.write(w, msg.toTree());
				link.sendReliable(w.toByteArray(), id);
				Net.debug("send " + msg.getString(TYPE) + " (" + w.length() + " bytes)");
			}
		}

		//unreliable, for animations and sounds which the next state corrects anyway
		public void sendEvent( Bundle msg ){
			StateTree.Writer w = new StateTree.Writer(null);
			w.writeByte(K_EVENT);
			StateTree.write(w, msg.toTree());
			link.sendUnreliable(w.toByteArray(), id);
		}

		//encodes a state with the session's string table, in the order of the reliable channel
		void sendState( StateEncoder encoder ){
			synchronized (lock){
				StateTree.Writer w = new StateTree.Writer(4096, sendTable);
				w.writeByte(K_STATE);
				if (encoder.write(w)) link.sendReliable(w.toByteArray(), id);
			}
		}

		/** Host: nothing more is expected from this device, it gets what was already sent and then the end. */
		public void dismiss(){
			channels.remove(id);
			link.dismiss(id);
		}

		/** Host: the same player has a new session, this one is forgotten without a word. */
		public void drop(){
			channels.remove(id);
			link.drop(id);
		}

		public boolean viaRelay(){
			return link.viaRelay(id);
		}

		public int rtt(){
			return link.rtt(id);
		}
	}

	private static final ConcurrentHashMap<Integer, Channel> channels = new ConcurrentHashMap<>();

	private static class Incoming {
		final Channel from;
		final Object what;

		Incoming( Channel from, Object what ){
			this.from = from;
			this.what = what;
		}
	}

	private static final ConcurrentLinkedQueue<Incoming> inbox = new ConcurrentLinkedQueue<>();

	public static void setHandler( Handler h ){
		handler = h;
	}

	public static NetLink link(){
		return link;
	}

	//client: the host is there
	public static boolean connected(){
		NetLink l = link;
		if (l == null) return false;
		NetLink.State s = l.state();
		return s == NetLink.State.CONNECTED || s == NetLink.State.DEGRADED;
	}

	/**
	 * Receives the events of one link. Events of a link which was already replaced (e.g. still
	 * queued while it was closed) are ignored, they must not reach the next connection.
	 */
	private static class LinkListener implements NetLink.Listener {

		volatile NetLink owner;

		private boolean current(){
			return owner != null && owner == link;
		}

		private void add( Channel from, Object what ){
			inbox.add(new Incoming(from, what));
		}

		@Override
		public void onSession( int id ) {
			if (!current()) return;
			//a client connects again: only the new session counts
			if (!owner.isHost()) channels.clear();
			Channel c = new Channel(owner, id);
			channels.put(id, c);
			add(c, message(CONNECTED));
			//the game doesn't run in the background (e.g. the host is still in the messenger), so the
			//host is told from here and not when the game handles the partner's hello
			if (Net.isHost() && ShatteredPixelDungeon.inBackground){
				Game.vibrate(300);
				Game.platform.notifyEvent(Messages.get(Net.class, "service_title"),
						Messages.get(NetHost.class, NetHost.gameStarted ? "somebody_back" : "somebody_joined"));
			}
		}

		@Override
		public void onState( int id, NetLink.State state, int reason ) {
			if (!current()) return;
			Channel c = channels.get(id);
			//the host has forgotten this session already
			if (c == null && owner.isHost()) return;
			NetLink.State before = c == null ? null : c.state;
			if (c != null) c.state = state;
			switch (state){
				case DEGRADED:
					add(c, message(DEGRADED));
					break;
				case CONNECTED:
					if (before == NetLink.State.DEGRADED || before == NetLink.State.LOST) add(c, message(RESTORED));
					break;
				case LOST: case CLOSED:
					Bundle d = message(DISCONNECTED);
					d.put("reason", reason);
					d.put("closed", state == NetLink.State.CLOSED);
					add(c, d);
					break;
				case REJECTED:
					Bundle r = message(REJECTED);
					r.put("reason", reason);
					add(c, r);
					break;
				default:
					break;
			}
		}

		@Override
		public void onReliable( int id, byte[] data ) {
			if (!current()) return;
			Channel c = channels.get(id);
			if (c == null) return;
			try {
				StateTree.Reader r = new StateTree.Reader(data, c.recvTable);
				int kind = r.readByte();
				if (kind == K_MESSAGE){
					add(c, Bundle.fromTree(StateTree.read(r)));
				} else if (kind == K_STATE && !owner.isHost()){
					StateSync.Update u = c.states.receive(r);
					if (u != null) add(c, u);
				}
			} catch (IOException | RuntimeException e){
				//the string tables don't match anymore, only a new session helps
				Net.debug("broken message, starting a new session: " + e);
				Game.reportException(e);
				owner.resetSession(id);
			}
		}

		@Override
		public void onUnreliable( int id, byte[] data ) {
			if (!current()) return;
			Channel c = channels.get(id);
			if (c == null) return;
			try {
				StateTree.Reader r = new StateTree.Reader(data, null);
				if (r.readByte() == K_EVENT){
					add(c, Bundle.fromTree(StateTree.read(r)));
				}
			} catch (IOException | RuntimeException e){
				//a broken event is only a missing animation
			}
		}
	}

	//starts hosting, returns false if the port can't be used
	public static boolean host( int port ){
		close();
		try {
			CoopInvite invite = CoopInvite.host(new java.util.ArrayList<String>());
			LinkListener listener = new LinkListener();
			link = NetLink.host(port, invite, listener);
			listener.owner = link;
			return true;
		} catch (IOException e){
			Net.debug("can't host on port " + port + ": " + e);
			link = null;
			return false;
		}
	}

	public static boolean join( CoopInvite invite ){
		close();
		try {
			LinkListener listener = new LinkListener();
			link = NetLink.join(invite, listener);
			listener.owner = link;
			return true;
		} catch (IOException e){
			Net.debug("can't open a socket: " + e);
			link = null;
			return false;
		}
	}

	public static void close(){
		NetLink l = link;
		link = null;
		if (l != null) l.close();
		channels.clear();
		inbox.clear();
	}

	//the app is being ended from outside: the others hear at once that this player is gone. Waits until it is sent
	public static void goodbye(){
		final NetLink l = link;
		if (l == null) return;
		Thread t = new Thread(){
			@Override
			public void run() {
				l.close();
				try { Thread.sleep(250); } catch (InterruptedException e) { /* ignored */ }
			}
		};
		t.setDaemon(true);
		t.start();
		try { t.join(500); } catch (InterruptedException e) { /* ignored */ }
	}

	public static Bundle message( String type ){
		Bundle b = new Bundle();
		b.put(TYPE, type);
		return b;
	}

	//to the host, or from the host to everyone who is connected
	public static void send( Bundle msg ){
		for (Channel c : channels.values()) c.send(msg);
	}

	public interface StateEncoder {
		//writes a state message, false if there is nothing to send
		boolean write( StateTree.Writer w );
	}

	//true if a newer state of the connection is already waiting, e.g. after the app was in the background
	static boolean newerStateWaiting( Channel channel ){
		for (Incoming in : inbox){
			if (in.from != channel || !(in.what instanceof Bundle)) continue;
			String type = ((Bundle) in.what).getString(TYPE);
			if (DEGRADED.equals(type) || RESTORED.equals(type) || DISCONNECTED.equals(type)) return true;
		}
		return false;
	}

	//called every frame on the render thread
	public static void update(){
		Incoming in;
		while ((in = inbox.poll()) != null){
			if (handler == null) continue;
			try {
				if (in.what instanceof StateSync.Update){
					//only the newest state matters if several arrived in one frame
					StateSync.Update u = (StateSync.Update) in.what;
					Incoming next;
					while ((next = inbox.peek()) != null && next.what instanceof StateSync.Update){
						inbox.poll();
						u = ((StateSync.Update) next.what).after(u);
					}
					handler.onState(u);
				} else {
					Bundle b = (Bundle) in.what;
					String type = b.getString(TYPE);
					if (!"ev".equals(type)) Net.debug("recv " + type);
					handler.onMessage(in.from, b);
				}
			} catch (Exception e){
				Game.reportException(e);
			}
		}
	}

	public static void sendIntent( Bundle intent ){
		Bundle msg = message("intent");
		msg.put("i", intent);
		send(msg);
	}
}
