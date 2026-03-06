	package view;
	import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;
	
	public class GameFrame extends JFrame{
	
		private ArrayList<JPanel> panelList;
		private JPanel currentPanel;
		private int screenWidth, screenHeight;
	    
		public GameFrame() {
			Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
			screenWidth = screenSize.width;
			screenHeight = screenSize.height;
			setSize(screenWidth, screenHeight);
			this.setLayout(null);
			this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			panelList = new ArrayList<>();
			panelList.add(new MainMenu(this));
			panelList.add(new GamePanel(this));
			panelList.add(new GameOver(this));
			panelList.add(new GameClear(this));
			switchPanel(panelList.get(0));
			
			this.setVisible(true);
		}
		
		// 패널 교체
		public void switchPanel(JPanel panel) {
			this.getContentPane().removeAll();
			if(panel == panelList.get(1)) {
				GamePanel newGamePanel = new GamePanel(this);
				panelList.set(1, newGamePanel);
				currentPanel = newGamePanel;
				((GamePanel)currentPanel).getGameManager().startGameLoop();
			}
			else {
				currentPanel = panel;
			}
			
			currentPanel.setBounds(0, 0, screenWidth, screenHeight);
			add(currentPanel);
			this.revalidate();
			currentPanel.repaint();
			currentPanel.requestFocusInWindow();
		}
		
		// 반환 메서드
		public JPanel getMainMenu() {
			return panelList.get(0);
		}
		public JPanel getGamePanel() {
			return panelList.get(1);
		}
		public JPanel getGameOver() {
			return panelList.get(2);
		}
		public int getScreenWidth() {
			return screenWidth;
		}
		public int getScreenHeight() {
			return screenHeight;
		}
		public JPanel getGameClear() {
			return panelList.get(3);
		}
	}
