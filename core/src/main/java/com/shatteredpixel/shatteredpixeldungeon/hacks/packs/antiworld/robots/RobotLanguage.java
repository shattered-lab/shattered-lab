/*
 * Shattered Lab, content pack "Antiworld: robots".
 * Ported from Antiworld Pixel Dungeon by artstrnv-code, GPL-3.0-or-later, based on Shattered Pixel Dungeon.
 * RobotLanguage: the language of the robots, the part of the fork's J$ that their programs need. A program is
 * parsed into a tree once and then run once per turn of its robot.
 *
 *   % or # comment to the end of the line, -- comment --, statements end with a line break or ;
 *   [create]::obj!by(int), n              also float, str, bool, object
 *   [set]::n => [math]::add n, 1          also sub, mul, div, mod
 *   [tools]::std!if`mark<a> [bigger] n, 3:       begin ... end
 *   [tools]::std!else`mark<a>:                  begin ... end, after the if of the same mark
 *   [tools]::std!while [smaller] n, 10:         begin ... end
 *   [io]::println.(n)
 *   [robot]::HP, [hero]::Target.Name, [sensors]::Enemies`0, list.length
 *   [robot]::move!(3, 4)
 * Comparisons: bigger, smaller, equal, different or unequal, biggerEqual, smallerEqual.
 *
 * Written anew for this game: the fork compiles J$ to a second language with functions, classes, links and a
 * library of its own. Here there is nothing but the tree: a program reaches only the objects of its Host, never a
 * class, a file or the game itself. Every node costs a step, and a run ends with an error when its steps are used
 * up; sizes of sources, texts and lists of variables and the nesting are limited too.
 */

package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.antiworld.robots;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RobotLanguage {

	private RobotLanguage(){}

	public static final int MAX_SOURCE = 16 * 1024, MAX_BLOCKS = 12, MAX_NESTING = 20, MAX_TEXT = 1024, MAX_VARIABLES = 64, MAX_ARGUMENTS = 8;

	//a mistake of the program: its message goes to the robot's log
	public static class Fault extends RuntimeException {
		public Fault(String message){
			super(message);
		}
	}

	//a value with readable fields and nothing else
	public interface Record {
		Object field(String name);
	}

	//the objects a program can use. Names are checked when it is compiled
	public interface Host {
		boolean has(String object);
		boolean hasProperty(String object, String name);
		boolean hasMethod(String object, String name);
		Object property(String object, String name);
		Object call(String object, String name, List<Object> arguments);
		void print(String text);
	}

	// ===== the tree =====

	private interface Expression {
		Object value(Run run);
	}

	private interface Statement {
		void run(Run run);
	}

	//one pass of a program
	private static final class Run {
		final Host host;
		final HashMap<String, Variable> variables = new HashMap<>();
		final HashMap<Object, Boolean> tests = new HashMap<>();
		int steps;

		Run(Host host, int steps){
			this.host = host;
			this.steps = steps;
		}

		void step(){
			if (--steps < 0) throw new Fault("step limit");
		}

		Variable variable(String name){
			Variable v = variables.get(name);
			if (v == null) throw new Fault("unknown name: " + name);
			return v;
		}
	}

	private static final class Variable {
		final String type;
		Object value;

		Variable(String type){
			this.type = type;
			switch (type){
				case "int":    value = 0L; break;
				case "float":  value = 0d; break;
				case "str":    value = ""; break;
				case "bool":   value = false; break;
				default:       value = null;
			}
		}

		void set(Object v){
			switch (type){
				case "int":
					if (!(v instanceof Long)) throw new Fault("expected int");
					break;
				case "float":
					if (!(v instanceof Number)) throw new Fault("expected float");
					v = ((Number) v).doubleValue();
					break;
				case "str":
					if (!(v instanceof String)) throw new Fault("expected str");
					break;
				case "bool":
					if (!(v instanceof Boolean)) throw new Fault("expected bool");
					break;
				default:
					break;
			}
			value = v;
		}
	}

	public static final class Program {
		private final List<Statement> body;

		private Program(List<Statement> body){
			this.body = body;
		}

		//throws Fault
		public void run(Host host, int steps){
			RobotLanguage.run(body, new Run(host, steps));
		}
	}

	private static void run(List<Statement> body, Run run){
		for (Statement s : body){
			run.step();
			s.run(run);
		}
	}

	// ===== values =====

	public static String text(Object v){
		String s = String.valueOf(v);
		return s.length() > MAX_TEXT ? s.substring(0, MAX_TEXT) : s;
	}

	private static boolean truth(Object v){
		if (!(v instanceof Boolean)) throw new Fault("expected bool");
		return (Boolean) v;
	}

	private static boolean compare(String op, Object a, Object b){
		if (op.equals("equal") || op.equals("unequal") || op.equals("different")){
			boolean same = a instanceof Number && b instanceof Number ? order(a, b) == 0 : a == null ? b == null : a.equals(b);
			return op.equals("equal") == same;
		}
		int c;
		if (a instanceof Number && b instanceof Number) c = order(a, b);
		else if (a instanceof String && b instanceof String) c = ((String) a).compareTo((String) b);
		else throw new Fault("these can't be compared");
		switch (op){
			case "bigger":  return c > 0;
			case "smaller": return c < 0;
			case "biggerEqual": return c >= 0;
			default: return c <= 0;
		}
	}

	private static int order(Object a, Object b){
		if (a instanceof Long && b instanceof Long) return Long.compare((Long) a, (Long) b);
		return Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue());
	}

	private static Object math(String op, Object a, Object b){
		if (op.equals("add") && (a instanceof String || b instanceof String)) return text(text(a) + text(b));
		if (!(a instanceof Number) || !(b instanceof Number)) throw new Fault("expected a number");
		if (a instanceof Long && b instanceof Long){
			long x = (Long) a, y = (Long) b;
			switch (op){
				case "add": return x + y;
				case "sub": return x - y;
				case "mul": return x * y;
				default:
					if (y == 0) throw new Fault("division by zero");
					if (op.equals("mod")) return y == -1 ? 0L : x % y;
					if (y != -1 && x % y == 0) return x / y;
					return (double) x / y;
			}
		}
		double x = ((Number) a).doubleValue(), y = ((Number) b).doubleValue();
		switch (op){
			case "add": return x + y;
			case "sub": return x - y;
			case "mul": return x * y;
			default:
				if (y == 0) throw new Fault("division by zero");
				return op.equals("mod") ? x % y : x / y;
		}
	}

	private static Object member(Object from, String name){
		if (from instanceof List && name.equals("length")) return (long) ((List<?>) from).size();
		if (from instanceof Record) return ((Record) from).field(name);
		throw new Fault(from == null ? "null has no " + name : "unknown property: " + name);
	}

	private static Object index(Object from, Object at){
		if (!(from instanceof List)) throw new Fault("not a list");
		if (!(at instanceof Long)) throw new Fault("expected int");
		List<?> list = (List<?>) from;
		long i = (Long) at;
		if (i < 0 || i >= list.size()) throw new Fault("index out of bounds: " + i);
		return list.get((int) i);
	}

	// ===== the parser =====

	//throws Fault. The names of the host's objects are checked at once
	public static Program compile(String source, Host names){
		if (source == null || source.length() > MAX_SOURCE) throw new Fault("the program is too long");
		Parser p = new Parser(lines(source), names);
		List<Statement> body = p.block(false, 0);
		if (body.isEmpty()) throw new Fault("empty program");
		return new Program(body);
	}

	//statements without comments; brackets, parentheses and quotes keep a line break or ; inside them
	private static List<String> lines(String source){
		List<String> out = new ArrayList<>();
		StringBuilder b = new StringBuilder();
		boolean quoted = false, comment = false, block = false;
		int depth = 0;
		for (int i = 0; i < source.length(); i++){
			char c = source.charAt(i);
			boolean end = c == '\n' || c == '\r', dashes = c == '-' && i + 1 < source.length() && source.charAt(i + 1) == '-';
			if (block){
				if (dashes){
					block = false;
					i++;
				} else if (!end) continue;
				c = ' ';
				if (!end) { b.append(c); continue; }
			}
			if (comment){
				if (!end) continue;
				comment = false;
			}
			if (quoted){
				if (end) throw new Fault("line break in a text");
				b.append(c);
				if (c == '\\' && i + 1 < source.length() && source.charAt(i + 1) != '\n') b.append(source.charAt(++i));
				else if (c == '"') quoted = false;
				continue;
			}
			if (!end && !dashes && (c == '#' || c == '%')) { comment = true; continue; }
			if (dashes) { block = true; i++; b.append(' '); continue; }
			if (c == '"') quoted = true;
			else if (c == '(') depth++;
			else if (c == ')' && --depth < 0) throw new Fault("unexpected )");
			if (depth == 0 && (end || c == ';')) flush(out, b);
			else b.append(end ? ' ' : c);
		}
		if (block) throw new Fault("unclosed comment");
		if (quoted) throw new Fault("unclosed text");
		if (depth != 0) throw new Fault("missing )");
		flush(out, b);
		return out;
	}

	private static void flush(List<String> out, StringBuilder b){
		String s = b.toString().trim();
		if (!s.isEmpty()) out.add(s);
		b.setLength(0);
	}

	private static List<String> split(String s){
		List<String> out = new ArrayList<>();
		if (s.trim().isEmpty()) return out;
		int depth = 0, from = 0;
		boolean quoted = false;
		for (int i = 0; i <= s.length(); i++){
			char c = i == s.length() ? ',' : s.charAt(i);
			if (i < s.length()){
				if (quoted){
					if (c == '\\') i++;
					else if (c == '"') quoted = false;
					continue;
				}
				if (c == '"') quoted = true;
				else if (c == '(') depth++;
				else if (c == ')') depth--;
			}
			if (c != ',' || depth != 0) continue;
			String part = s.substring(from, Math.min(i, s.length())).trim();
			if (part.isEmpty()) throw new Fault("something is missing by a comma");
			out.add(part);
			from = i + 1;
		}
		if (out.size() > MAX_ARGUMENTS) throw new Fault("too many arguments");
		return out;
	}

	private static boolean name(String s){
		if (s.isEmpty() || s.length() > 64) return false;
		for (int i = 0; i < s.length(); i++){
			char c = s.charAt(i);
			if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_' || i > 0 && c >= '0' && c <= '9')) return false;
		}
		return true;
	}

	private static String checked(String s){
		if (!name(s)) throw new Fault("bad name: " + text(s));
		return s;
	}

	private static final class Parser {

		private final List<String> lines;
		private final Host names;
		private int at;

		Parser(List<String> lines, Host names){
			this.lines = lines;
			this.names = names;
		}

		List<Statement> body(int depth){
			if (at >= lines.size() || !lines.get(at++).equals("begin")) throw new Fault("missing begin");
			return block(true, depth + 1);
		}

		List<Statement> block(boolean nested, int depth){
			if (depth > MAX_BLOCKS) throw new Fault("too many blocks in blocks");
			List<Statement> out = new ArrayList<>();
			Map<String, Object> marks = new HashMap<>();
			while (at < lines.size()){
				String s = lines.get(at++);
				if (s.equals("end")){
					if (!nested) throw new Fault("end without begin");
					return out;
				}
				if (s.startsWith("[tools]::std!if`")){
					int close = mark(s, 16);
					String mark = s.substring(21, close).trim();
					if (marks.containsKey(mark)) throw new Fault("two ifs with the mark " + text(mark));
					final Object key = new Object();
					marks.put(mark, key);
					final Expression test = condition(s.substring(close + 1));
					final List<Statement> body = body(depth);
					out.add(run -> {
						boolean yes = truth(test.value(run));
						run.tests.put(key, yes);
						if (yes) RobotLanguage.run(body, run);
					});
				} else if (s.startsWith("[tools]::std!else`")){
					int close = mark(s, 18);
					String mark = s.substring(23, close).trim();
					if (!s.substring(close + 1).trim().equals(":")) throw new Fault("missing :");
					final Object key = marks.remove(mark);
					if (key == null) throw new Fault("else without an if: " + text(mark));
					final List<Statement> body = body(depth);
					out.add(run -> {
						if (Boolean.FALSE.equals(run.tests.get(key))) RobotLanguage.run(body, run);
					});
				} else if (s.startsWith("[tools]::std!while ")){
					final Expression test = condition(s.substring(18));
					final List<Statement> body = body(depth);
					out.add(run -> {
						while (truth(test.value(run))){
							run.step();
							RobotLanguage.run(body, run);
						}
					});
				} else out.add(statement(s));
			}
			if (nested) throw new Fault("missing end");
			return out;
		}

		//mark<...> from a place: where its > is
		private int mark(String s, int from){
			int close = s.indexOf('>', from);
			if (!s.startsWith("mark<", from) || close < 0 || close == from + 5 || close - from > 85) throw new Fault("expected mark<name>");
			return close;
		}

		// [op] a, b:
		private Expression condition(String s){
			s = s.trim();
			int close = s.indexOf(']');
			if (!s.startsWith("[") || close < 0 || !s.endsWith(":")) throw new Fault("expected [comparison] a, b:");
			final String op = s.substring(1, close).trim();
			switch (op){
				case "bigger": case "smaller": case "equal": case "different": case "unequal": case "biggerEqual": case "smallerEqual": break;
				default: throw new Fault("unknown comparison: " + text(op));
			}
			List<String> two = split(s.substring(close + 1, s.length() - 1));
			if (two.size() != 2) throw new Fault("a comparison needs two values");
			final Expression a = expression(two.get(0), 0), b = expression(two.get(1), 0);
			return run -> {
				run.step();
				return compare(op, a.value(run), b.value(run));
			};
		}

		private Statement statement(String s){
			if (s.startsWith("[create]::obj!by(")){
				int close = s.indexOf(')');
				final String type = s.substring(17, close).trim();
				switch (type){
					case "int": case "float": case "str": case "bool": case "object": break;
					default: throw new Fault("unknown type: " + text(type));
				}
				String rest = s.substring(close + 1).trim();
				if (!rest.startsWith(",")) throw new Fault("missing ,");
				final String name = free(rest.substring(1).trim());
				return run -> {
					if (run.variables.size() >= MAX_VARIABLES && !run.variables.containsKey(name)) throw new Fault("too many names");
					run.variables.put(name, new Variable(type));
				};
			}
			if (s.startsWith("[set]::")){
				int arrow = s.indexOf("=>");
				if (arrow < 0) throw new Fault("missing =>");
				final String name = free(s.substring(7, arrow).trim());
				final Expression value = expression(s.substring(arrow + 2), 0);
				return run -> run.variable(name).set(value.value(run));
			}
			if ((s.startsWith("[io]::println.(") || s.startsWith("[io]::println!(")) && s.endsWith(")")){
				final Expression value = expression(s.substring(15, s.length() - 1), 0);
				return run -> run.host.print(text(value.value(run)));
			}
			if (s.startsWith("[read]::")){
				final Expression value = expression(s.substring(8), 0);
				return run -> run.host.print(text(value.value(run)));
			}
			final Expression e = expression(s, 0);
			return run -> e.value(run);
		}

		//a name for a variable: none of the objects
		private String free(String s){
			checked(s);
			if (names.has(s) || s.equals("begin") || s.equals("end") || s.equals("true") || s.equals("false") || s.equals("null")) throw new Fault("reserved name: " + s);
			return s;
		}

		private Expression expression(String source, int depth){
			if (depth > MAX_NESTING) throw new Fault("too much in one line");
			String s = source.trim();
			if (s.isEmpty()) throw new Fault("a value is missing");
			char c = s.charAt(0);
			if (c == '"') return constant(quoted(s));
			if (c >= '0' && c <= '9' || c == '-' || c == '+' || c == '.') return constant(number(s));
			if (s.equals("true") || s.equals("false")) return constant(s.equals("true"));
			if (s.equals("null")) return constant(null);
			if (s.startsWith("[read]::")) return expression(s.substring(8), depth + 1);
			if (s.startsWith("[math]::")) return math(s, depth);
			if (s.equals("begin") || s.equals("end")) throw new Fault("unexpected " + s);
			if (c != '[') return path(null, s);
			int close = s.indexOf("]::");
			if (close < 0) throw new Fault("expected [object]::name");
			final String object = s.substring(1, close);
			if (!names.has(object)) throw new Fault("unknown object: " + text(object));
			String rest = s.substring(close + 3);
			int open = rest.indexOf('(');
			if (open < 0) return path(object, rest);
			if (!rest.endsWith(")")) throw new Fault("missing )");
			String called = rest.substring(0, open).trim();
			final String method = checked(called.endsWith("!") || called.endsWith(".") ? called.substring(0, called.length() - 1) : called);
			if (!names.hasMethod(object, method)) throw new Fault("unknown method: " + object + "." + method);
			final List<Expression> arguments = new ArrayList<>();
			for (String part : split(rest.substring(open + 1, rest.length() - 1))) arguments.add(expression(part, depth + 1));
			return run -> {
				run.step();
				ArrayList<Object> values = new ArrayList<>();
				for (Expression a : arguments) values.add(a.value(run));
				return run.host.call(object, method, Collections.unmodifiableList(values));
			};
		}

		private Expression constant(final Object value){
			return run -> {
				run.step();
				return value;
			};
		}

		private Expression math(String s, int depth){
			int space = 8;
			while (space < s.length() && s.charAt(space) >= 'a' && s.charAt(space) <= 'z') space++;
			final String op = s.substring(8, space);
			switch (op){
				case "add": case "sub": case "mul": case "div": case "mod": break;
				default: throw new Fault("unknown operation: " + text(op));
			}
			String rest = s.substring(space).trim();
			if (rest.startsWith("(") && rest.endsWith(")")) rest = rest.substring(1, rest.length() - 1);
			List<String> two = split(rest);
			if (two.size() != 2) throw new Fault("math needs two values");
			final Expression a = expression(two.get(0), depth + 1), b = expression(two.get(1), depth + 1);
			return run -> {
				run.step();
				return RobotLanguage.math(op, a.value(run), b.value(run));
			};
		}

		//name or [object]::Property, then any .field and `index (a number or a name)
		private Expression path(final String object, String s){
			int end = 0;
			while (end < s.length() && s.charAt(end) != '.' && s.charAt(end) != '`') end++;
			final String first = checked(s.substring(0, end));
			if (object != null && !names.hasProperty(object, first)) throw new Fault("unknown property: " + object + "." + first);
			final List<String> steps = new ArrayList<>();
			while (end < s.length()){
				int from = end++;
				while (end < s.length() && s.charAt(end) != '.' && s.charAt(end) != '`') end++;
				String part = s.substring(from + 1, end);
				boolean digits = s.charAt(from) == '`' && !part.isEmpty() && part.length() <= 6;
				for (int i = 0; digits && i < part.length(); i++) digits = part.charAt(i) >= '0' && part.charAt(i) <= '9';
				if (!digits) checked(part);
				if (steps.size() >= MAX_NESTING) throw new Fault("too much in one line");
				steps.add(s.charAt(from) + part);
			}
			return run -> {
				run.step();
				Object v = object != null ? run.host.property(object, first) : run.variable(first).value;
				for (String step : steps){
					run.step();
					String part = step.substring(1);
					if (step.charAt(0) == '.') v = member(v, part);
					else v = index(v, part.charAt(0) <= '9' ? (Object) Long.parseLong(part) : run.variable(part).value);
				}
				return v;
			};
		}

		private static String quoted(String s){
			StringBuilder b = new StringBuilder();
			for (int i = 1; i < s.length(); i++){
				char c = s.charAt(i);
				if (c == '"'){
					if (i != s.length() - 1 || b.length() > MAX_TEXT) break;
					return b.toString();
				}
				if (c == '\\' && i + 1 < s.length()){
					c = s.charAt(++i);
					if (c == 'n') c = '\n';
					else if (c == 't') c = '\t';
				}
				b.append(c);
			}
			throw new Fault("bad text");
		}

		private static Object number(String s){
			boolean point = false, any = false;
			for (int i = 0; i < s.length(); i++){
				char c = s.charAt(i);
				if (c == '.' && !point) point = true;
				else if (c >= '0' && c <= '9') any = true;
				else if (i != 0 || c != '-' && c != '+') throw new Fault("bad number: " + text(s));
			}
			if (!any || s.length() > 19) throw new Fault("bad number: " + text(s));
			return point ? (Object) Double.parseDouble(s) : (Object) Long.parseLong(s.startsWith("+") ? s.substring(1) : s);
		}
	}
}
