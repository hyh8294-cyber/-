package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JPanel;

public class GameClear extends JPanel implements MouseListener{
	private GameFrame gameFrame;
	public GameClear(GameFrame gameFrame){
		this.gameFrame = gameFrame;
		this.setBackground(Color.BLACK);
		this.addMouseListener(this);
		this.setFocusable(true);
	}
	public void mouseClicked(MouseEvent e) {
		gameFrame.switchPanel(gameFrame.getMainMenu());
	}
	public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		g.setColor(Color.WHITE);
		g.drawString("메인메뉴로 돌아가려면 아무거나 클릭 하세요", 520, 310);
		g.drawString("게임 클리어!", 620, 330);
	}
}
