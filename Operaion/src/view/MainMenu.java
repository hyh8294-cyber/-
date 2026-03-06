package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class MainMenu extends JPanel implements MouseListener{
	private BufferedImage backGoundImage;
	private GameFrame gameFrame;
	public MainMenu(GameFrame gameFrame) {
		
		try {
			backGoundImage = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/background.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
		this.gameFrame = gameFrame; 
		this.addMouseListener(this);
		this.setFocusable(true);
		repaint();
	}
	public void mouseClicked(MouseEvent e) {
		if((e.getX() >= gameFrame.getScreenWidth()/2 - 100) && (e.getX() <= gameFrame.getScreenWidth()/2+100) && (e.getY() >= gameFrame.getScreenHeight()/2- 50) && (e.getY() <= gameFrame.getScreenHeight()/2)){
			gameFrame.switchPanel(gameFrame.getGamePanel());
		}
	}
	public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(backGoundImage, 0, 0, gameFrame.getScreenWidth(), gameFrame.getScreenHeight(), null);
		g.setColor(Color.DARK_GRAY);
		int rextX = gameFrame.getScreenWidth()/2 - 100;
		int rextY = gameFrame.getScreenHeight()/2 -50;
		g.fillRect(rextX, rextY, 200, 50);
		g.setColor(Color.WHITE);
		g.drawString("Game Start", rextX + 70, rextY + 20);
	}	
}
