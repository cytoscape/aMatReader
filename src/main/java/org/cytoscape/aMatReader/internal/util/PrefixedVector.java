package org.cytoscape.aMatReader.internal.util;

import java.util.Vector;

public class PrefixedVector extends Vector<String> {
	/**
	 * 
	 */
	private static final long serialVersionUID = 7863329734788756862L;
	private String prefix = "";

	public PrefixedVector() {
		super();
	}

	public PrefixedVector(Vector<String> v) {
		super();
		for (String s : v) {
			add(s);
		}
	}

	public PrefixedVector(String[] v) {
		super();
		for (String s : v) {
			add(s);
		}
	}
	
	/** Keeps the prefix that all names share. It ends with a dot. */
	private void updatePrefix(String s){
		if (size() == 0)
			prefix = s.substring(0, s.lastIndexOf('.') + 1);
		while (!s.startsWith(prefix))
			prefix = prefix.substring(0, prefix.lastIndexOf('.', prefix.length() - 2) + 1);
	}

	public boolean add(String s) {
		if (s.isEmpty())
			return false;
		updatePrefix(s);
		return super.add(s);
	}

	public boolean hasPrefix() {
		return !prefix.isEmpty();
	}

	public String getPrefix() {
		return prefix;
	}
}
