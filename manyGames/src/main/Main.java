package main;

import ui.UserFrame;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new UserFrame());
	}
}
