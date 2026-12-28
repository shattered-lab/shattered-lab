/*
 * Shattered Lab, a modification of Shattered Pixel Dungeon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidGraphics;
import com.watabou.noosa.TextInput;

/**
 * The keyboard writes into this text field of the system, the game shows the same text in its own one.
 * libGDX takes single key presses and asks for a password keyboard, which has neither swiping nor suggestions
 * and opens with latin letters. Everything here runs on the UI thread.
 */
@SuppressWarnings("ViewConstructor")
class KeyboardField extends EditText {

	private static final int TRIES = 12;
	private static final int TRY_AGAIN_MS = 50;

	private TextInput input;
	//changes which come from the game and must not go back to it
	private boolean fromGame = false;
	private boolean ready = false;
	private boolean multiline = false;
	private int maxLength = 0;
	private int tries;
	//counts what the player changed here
	private int typed = 0;

	private final Runnable showKeyboard = new Runnable() {
		@Override
		public void run() {
			if (input == null) return;
			//right after it got the focus the system may not know this field yet
			if (!keyboard().showSoftInput( KeyboardField.this, 0 ) && --tries > 0) postDelayed( this, TRY_AGAIN_MS );
		}
	};

	KeyboardField( Activity activity ){
		super( activity );
		setBackground( null );
		setPadding( 0, 0, 0, 0 );
		setTextColor( Color.TRANSPARENT );
		setCursorVisible( false );
		setLongClickable( false );
		setScrollContainer( false );
		setFocusable( false );
		if (Build.VERSION.SDK_INT >= 26){
			setImportantForAutofill( View.IMPORTANT_FOR_AUTOFILL_NO );
			setDefaultFocusHighlightEnabled( false );
		}

		addTextChangedListener( new TextWatcher() {
			@Override
			public void beforeTextChanged( CharSequence s, int start, int count, int after ) {}
			@Override
			public void onTextChanged( CharSequence s, int start, int before, int count ) {}
			@Override
			public void afterTextChanged( Editable s ) {
				tellGame();
			}
		} );
		setOnEditorActionListener( new TextView.OnEditorActionListener() {
			@Override
			public boolean onEditorAction( TextView v, int actionId, KeyEvent event ) {
				final TextInput to = input;
				if (multiline) return false;
				//a hardware enter key is reported when it goes down and when it goes up
				if (to == null || event != null && event.getAction() != KeyEvent.ACTION_DOWN) return true;
				Gdx.app.postRunnable( new Runnable() {
					@Override
					public void run() {
						to.enterTyped();
					}
				} );
				return true;
			}
		} );

		//at the top, so that the window doesn't have to move for the keyboard, and as good as invisible
		activity.addContentView( this, new FrameLayout.LayoutParams( ViewGroup.LayoutParams.MATCH_PARENT, 1, Gravity.TOP ) );
		ready = true;
	}

	void open( TextInput input, boolean multiline ){
		int type = InputType.TYPE_CLASS_TEXT;
		if (input.isCode())  type |= InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
		else                 type |= InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT;
		if (multiline)       type |= InputType.TYPE_TEXT_FLAG_MULTI_LINE;

		this.multiline = multiline;
		boolean another = input != this.input;
		if (another){
			//the game sends the text of the new field with its next frame
			this.input = null;
			maxLength = 0;
			setFilters( new InputFilter[0] );
			setText( "" );
			this.input = input;
		}
		if (another || type != getInputType()){
			fromGame = true;
			setInputType( type );
			fromGame = false;
			setImeOptions( EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN
					| (multiline ? EditorInfo.IME_ACTION_NONE : EditorInfo.IME_ACTION_DONE) );
			keyboard().restartInput( this );
		}

		setFocusable( true );
		setFocusableInTouchMode( true );
		requestFocus();
		removeCallbacks( showKeyboard );
		tries = TRIES;
		post( showKeyboard );
	}

	//the text field stays open, e.g. to look at the game behind the keyboard
	void hideKeyboard(){
		removeCallbacks( showKeyboard );
		keyboard().hideSoftInputFromWindow( getWindowToken(), 0 );
	}

	void close(){
		if (input == null) return;
		hideKeyboard();
		input = null;
		setText( "" );
		setFocusable( false );
		game().requestFocus();
	}

	//seen: the last change of the player the game knew then. A newer one is on its way to the game and wins,
	//the word which is just being typed must not be taken away
	void show( TextInput input, String text, int from, int to, int maxLength, int seen ){
		if (input != this.input || seen != 0 && seen != typed) return;
		fromGame = true;
		if (maxLength != this.maxLength){
			this.maxLength = maxLength;
			setFilters( maxLength > 0 ? new InputFilter[]{ new InputFilter.LengthFilter( maxLength ) } : new InputFilter[0] );
		}
		if (!text.contentEquals( getText() )) setText( text );
		int length = getText().length();
		setSelection( Math.min( from, length ), Math.min( to, length ) );
		fromGame = false;
	}

	private void tellGame(){
		//(the constructor of the text field changes the selection already)
		if (!ready || fromGame || input == null) return;
		final TextInput to = input;
		final String text = getText().toString();
		final int change = ++typed;
		final int start = Math.max( 0, getSelectionStart() ), end = Math.max( 0, getSelectionEnd() );
		Gdx.app.postRunnable( new Runnable() {
			@Override
			public void run() {
				to.typed( text, start, end, change );
			}
		} );
	}

	@Override
	protected void onSelectionChanged( int from, int to ) {
		super.onSelectionChanged( from, to );
		tellGame();
	}

	@Override
	public boolean onTouchEvent( MotionEvent event ) {
		return false;
	}

	//the back button belongs to the game
	@Override
	public boolean onKeyDown( int code, KeyEvent event ) {
		if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE) return game().dispatchKeyEvent( event );
		return super.onKeyDown( code, event );
	}

	@Override
	public boolean onKeyUp( int code, KeyEvent event ) {
		if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE) return game().dispatchKeyEvent( event );
		return super.onKeyUp( code, event );
	}

	private static View game(){
		return ((AndroidGraphics) Gdx.graphics).getView();
	}

	private InputMethodManager keyboard(){
		return (InputMethodManager) getContext().getSystemService( Context.INPUT_METHOD_SERVICE );
	}
}
