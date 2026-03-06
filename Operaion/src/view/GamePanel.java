package view;

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.JPanel;

import Core.GameManager;

public class GamePanel extends JPanel{
	GameManager gameManager;

	public GamePanel(GameFrame gameFrame) {
		setLayout(null);
		gameManager = new GameManager(this, gameFrame);
		this.addKeyListener(gameManager);
        this.addMouseListener(gameManager);
        this.addMouseMotionListener(gameManager);
        this.setFocusable(true);
	}
	public GameManager getGameManager() {
		return gameManager;
	}
	protected void paintComponent(Graphics g) {
	    g.fillRect(0, 0, getWidth(), getHeight());
		String gameState= gameManager.getGameState();
		if(gameState == "Game Start") gameManager.draw(g);
		else if(gameState == "Game Pause") gameManager.draw(g);
		
	}
}
