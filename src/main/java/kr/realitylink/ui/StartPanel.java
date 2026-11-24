package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class StartPanel extends JPanel {

	public StartPanel(Runnable onStart) {

		setLayout(new BorderLayout());

		ImageIcon image = new ImageIcon(getClass().getResource("/assets/room/start.png"));

		JLabel label = new JLabel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				g.drawImage(image.getImage(), 0, 0, getWidth(), getHeight(), this);
			}
		};

		label.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					onStart.run();
				}
			}
		});

		add(label, BorderLayout.CENTER);
	}
}