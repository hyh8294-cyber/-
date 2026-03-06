package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import Core.Camera;
import Core.GameManager;
import Core.GameTimer;
import Object.Exp;
import entity.EnemyBoss;
import entity.Player;
import system.Upgrade;
import system.UpgradeManager;

public class GameUI {
	private GameManager gameManager;
    private GameFrame gameFrame;
    private GamePanel gamePanel;

    // UI 패널
    private JPanel upgradePanel, optionPanel, upgradeStatusPanel;
    private ArrayList<UpgradeButton> upgrades;
    private ArrayList<JButton> optionButtonList;

    // 이미지 리소스 
    private BufferedImage gunImageSheet, ripleImage, shotgunImage;
  
    // 내부 클래스(업그레이드 버튼에 업그레이드 증강 저장) 
    public class UpgradeButton extends JButton{
    	private Upgrade upgrade;
    	public UpgradeButton(Upgrade upgrade) {
    		this.upgrade = upgrade;
    		setLayout(new BorderLayout());
    		setBackground(Color.LIGHT_GRAY);
    		setOpaque(true);
    		setPreferredSize(new Dimension(250, 350));
    		JLabel nameLabel = new JLabel("<html>" + upgrade.getDisplayName() + "<html>", CENTER);
            JLabel descLabel = new JLabel("<html>" + upgrade.getDescription() + "<html>", CENTER);
            add(nameLabel, BorderLayout.NORTH);
            add(descLabel, BorderLayout.CENTER);
    	}
    	public Upgrade getupgrade() {
    		return upgrade;
    	}
    }

	public GameUI(GameManager gameManager, GameFrame gameFrame, GamePanel gamePanel) {
		this.gameManager = gameManager;
		this.gameFrame = gameFrame;
		this.gamePanel = gamePanel;
		
		// 이미지
		try {
			gunImageSheet = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/gun.jpg"));
			ripleImage = gunImageSheet.getSubimage(100, 449, 387, 127);
			shotgunImage = gunImageSheet.getSubimage(555, 454, 370, 123);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
	}
	
	// 버튼 연동을 위한 반환 메서드
	public ArrayList<UpgradeButton> getUpgradeList(){
		return upgrades;
	}
	
	// 반환 메서드
    public JPanel getOptionPanel() {
    	return optionPanel;
    }
    public ArrayList<JButton> getOptionList(){
    	return optionButtonList;
    }
    public JPanel getUpgradePanel() {
    	return upgradePanel;
    }
    public JPanel getUpgradeStatusPanel() {
    	return upgradeStatusPanel;
    }
    
	// 업그레이드 증강 UI
    public void UpgradeSelectionUI(UpgradeManager upgradeManager) {
    	upgradePanel = new JPanel();
    	upgradePanel.setBackground(Color.DARK_GRAY);
    	upgradePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 30));
    	int containerW = (int)(gameFrame.getScreenWidth() * 0.6);
        int containerH = (int)(gameFrame.getScreenHeight() * 0.5);
        upgradePanel.setBounds((gameFrame.getScreenWidth() - containerW) / 2, (gameFrame.getScreenHeight() - containerH) / 2, containerW, containerH);
    	upgrades = new ArrayList<>();
    	for(Upgrade upgrade : upgradeManager.getUpgradeList(3)) {
    		UpgradeButton button = new UpgradeButton(upgrade);
    		button.addMouseListener(gameManager);
    		upgrades.add(button);
    		upgradePanel.add(button);
    	}
    	gamePanel.add(upgradePanel);
    	gamePanel.revalidate();
    	
    }

    // esc UI
    public void optionUI() {
    	optionPanel = new JPanel();
    	optionPanel.setBackground(Color.DARK_GRAY);
    	optionPanel.setLayout(new BoxLayout(optionPanel, BoxLayout.Y_AXIS));
    	
    	int containerW = (int)(gameFrame.getScreenWidth() * 0.4);
        int containerH = (int)(gameFrame.getScreenHeight() * 0.5);
        optionPanel.setBounds((gameFrame.getScreenWidth() - containerW) / 2, (gameFrame.getScreenHeight() - containerH) / 2, containerW, containerH);
        optionButtonList = new ArrayList<>();
        optionButtonList.add(new JButton("메인 메뉴로 돌아가기"));
        optionButtonList.add(new JButton("업그레이드 상태창"));
        optionButtonList.add(new JButton("계속하기"));
        optionPanel.add(Box.createVerticalStrut(30));
        Dimension buttonSize = new Dimension(250, 50);
    	for(JButton optionbutton : optionButtonList) {
    		optionbutton.setPreferredSize(buttonSize);
    		optionbutton.setMaximumSize(buttonSize);
    		optionbutton.setAlignmentX(Component.CENTER_ALIGNMENT); // 수평 중앙 정렬
            optionbutton.setBackground(Color.WHITE); 
            optionbutton.addMouseListener(gameManager);
    		optionbutton.addMouseListener(gameManager);
    		optionPanel.add(Box.createVerticalStrut(20));
    		optionPanel.add(optionbutton);
    		
    	}
    	gamePanel.add(optionPanel);
    	gamePanel.revalidate();
    }
    
    // esc -> 업그레이드 상태창 UI
    public void upgradeStatusUI(ArrayList<Upgrade> upgradeList, Player player, Exp exp) {
    	upgradeStatusPanel = new JPanel();
    	upgradeStatusPanel.setBackground(Color.DARK_GRAY);
    	upgradeStatusPanel.setLayout(new BoxLayout(upgradeStatusPanel, BoxLayout.Y_AXIS));
    	int containerW = (int)(gameFrame.getScreenWidth() * 0.5);
        int containerH = (int)(gameFrame.getScreenHeight() * 0.5);
        upgradeStatusPanel.setBounds((gameFrame.getScreenWidth() - containerW) / 2, (gameFrame.getScreenHeight() - containerH) / 2, containerW, containerH);
        ArrayList<JLabel> a = new ArrayList<>();
        a.add(new JLabel("플레이어"));
        if(upgradeList.get(8).getCurrentLevel() == 0) a.add(new JLabel("	속도 : " + (player.getSpeed())));
        else a.add(new JLabel("	속도 : " + (player.getSpeed() * (1 + upgradeList.get(8).getApplyValue()))));
        if(upgradeList.get(9).getCurrentLevel() == 0) a.add(new JLabel("	최대HP : " + (player.getMaxHp())));
        else a.add(new JLabel("	최대HP : " + (player.getMaxHp() + upgradeList.get(9).getApplyValue())));
        if(upgradeList.get(11).getCurrentLevel() == 0) a.add(new JLabel("	대쉬속도 : " + (player.getDashSpeed())));
        else a.add(new JLabel("	대쉬속도 : " + (player.getDashSpeed() * (1 + upgradeList.get(11).getApplyValue()))));
        if(upgradeList.get(12).getCurrentLevel() == 0) a.add(new JLabel("	대쉬 재사용 시간 : " + (player.getDashCoolMax())));
        else a.add(new JLabel("	대쉬 재사용 시간 : " + (player.getDashCoolMax()* (1 + upgradeList.get(12).getApplyValue()))));
        if(upgradeList.get(10).getCurrentLevel() == 0) a.add(new JLabel("	무적시간 : " + (player.getinvulnDuration())));
        else a.add(new JLabel("	무적시간 : " + (player.getinvulnDuration() * (1 + upgradeList.get(10).getApplyValue()))));
        
        a.add(new JLabel("라이플"));
        if(upgradeList.get(0).getCurrentLevel() == 0) a.add(new JLabel("	데미지 : " + (player.getWeaponList().get(0).getDamage())));
        else a.add(new JLabel("	데미지 : " + (player.getWeaponList().get(0).getDamage() * (1 + upgradeList.get(0).getApplyValue()))));
        if(upgradeList.get(1).getCurrentLevel() == 0) a.add(new JLabel("	발사 속도 : " + (player.getWeaponList().get(0).getFireCool())));
        else a.add(new JLabel("	발사 속도 : " + (player.getWeaponList().get(0).getFireCool() * (1 + upgradeList.get(1).getApplyValue()))));
        if(upgradeList.get(2).getCurrentLevel() == 0) a.add(new JLabel("	탄창량 : " + (player.getWeaponList().get(0).getBulletMaxSize())));
        else a.add(new JLabel("	탄창량 : " + (player.getWeaponList().get(0).getBulletMaxSize() + upgradeList.get(2).getApplyValue())));
        if(upgradeList.get(3).getCurrentLevel() == 0) a.add(new JLabel("	재장전 속도 : " + (player.getWeaponList().get(0).getReloadTime())));
        else a.add(new JLabel("	재장전 속도 : " + (player.getWeaponList().get(0).getReloadTime() * (1 + upgradeList.get(3).getApplyValue()))));

        a.add(new JLabel("샷건"));
        if(upgradeList.get(4).getCurrentLevel() == 0) a.add(new JLabel("	데미지 : " + (player.getWeaponList().get(1).getDamage())));
        else a.add(new JLabel("	데미지 : " + (player.getWeaponList().get(1).getDamage() *  (1 + upgradeList.get(4).getApplyValue()))));
        if(upgradeList.get(5).getCurrentLevel() == 0) a.add(new JLabel("	발사 속도 : " + (player.getWeaponList().get(1).getFireCool())));
        else a.add(new JLabel("	발사 속도 : " + (player.getWeaponList().get(1).getFireCool() * (1 + upgradeList.get(5).getApplyValue()))));
        if(upgradeList.get(6).getCurrentLevel() == 0) a.add(new JLabel("	탄창량 : " + (player.getWeaponList().get(1).getBulletMaxSize())));
        else a.add(new JLabel("	탄창량 : " + (player.getWeaponList().get(1).getBulletMaxSize() + upgradeList.get(6).getApplyValue())));
        if(upgradeList.get(7).getCurrentLevel() == 0) a.add(new JLabel("	재장전 속도 : " + (player.getWeaponList().get(1).getReloadTime())));
        else a.add(new JLabel("	재장전 속도 : " + (player.getWeaponList().get(1).getReloadTime() * (1 + upgradeList.get(7).getApplyValue()))));
        
        a.add(new JLabel("유틸리티"));
        if(upgradeList.get(13).getCurrentLevel() == 0) a.add(new JLabel("	획득당 경험치량 : " + (exp.getValue())));
        else a.add(new JLabel("	획득당 경험치량 : " + (exp.getValue() * (1 + upgradeList.get(13).getApplyValue()))));
        if(upgradeList.get(14).getCurrentLevel() == 0) a.add(new JLabel("	경험치 구슬 획득 반경 : " + (exp.getHitBoxWidth())));
        else a.add(new JLabel("	경험치 구슬 획득 반경 : " + (exp.getHitBoxWidth() + upgradeList.get(14).getApplyValue())));
        if(upgradeList.get(15).getCurrentLevel() == 0) a.add(new JLabel("	획득 경험치 구슬 갯수 " + (player.getExpCount())));
        else a.add(new JLabel("	획득 경험치 구슬 갯수 " + (player.getExpCount() + upgradeList.get(15).getApplyValue())));
        
        for (JLabel label : a) {
            label.setForeground(Color.WHITE);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            upgradeStatusPanel.add(label);
        }
        gamePanel.add(upgradeStatusPanel);
        gamePanel.revalidate();
        gamePanel.repaint();
    }
    
    // 게임 진행 상태 UI
	public void draw(Graphics g, Camera camera, Player player, GameTimer gameTimer, EnemyBoss enemyBoss) {
		g.setColor(Color.DARK_GRAY);
		g.fillRect(0, 0, gameFrame.getWidth(), 20);
		double expRatio = player.getCurrentExp() / player.getMaxExp();
	    int currentExpWidth = (int)(gameFrame.getWidth() * expRatio);
	    g.setColor(Color.BLUE);
	    g.fillRect(0, 0, currentExpWidth, 20);
	    
	    g.setColor(Color.GRAY);
	    g.fillRect(10, 40, 50, 50);
	    if(player.getWeaponList().get(0).isSelected()) {
	    	g.drawImage(ripleImage, 10, 40, 80, 50, null);
	    }
	    else {
	    	g.drawImage(shotgunImage, 10, 40, 80, 50, null);
	    }
	    
	    g.setColor(Color.BLACK);
	    g.fillRect(95, 45, 200, 20);
	    double hpRatio = player.getCurrentHp() / player.getMaxHp();
	    int currentHpWidth = (int)(200 * hpRatio);
	    g.setColor(Color.RED);
	    g.fillRect(95, 45, currentHpWidth, 20);
	    g.setColor(Color.WHITE);
	    g.drawString("HP: " + player.getStringHp(), 100, 60);
	  
		String gameTime = gameTimer.changeTimetoString();
		g.setColor(Color.WHITE);
		g.drawString(gameTime, gameFrame.getWidth()/2, 60);
		
		String level = String.valueOf(player.getLevel());
		g.drawString("LV " + level, gameFrame.getWidth() - 50, 40);
		
		if(gameManager.isBossAlive()) {
			g.setColor(Color.WHITE);
			g.drawString("BOSS 혼돈술사", 750, 85);
		    if(enemyBoss.isSkill()) {
		    	if(enemyBoss.getSkill() == 0) {
		    		g.drawString("BOSS가 방향의 저주를 내립니다.", 730, 150);
		    	}
		    	else {
		    		g.drawString("BOSS가 속도의 저주를 내립니다.", 730, 150);
		    	}
		    }
			g.setColor(Color.BLACK);
		    g.fillRect(400, 100, (gameFrame.getWidth()/2), 20);
			hpRatio = enemyBoss.getCurrentHp() / enemyBoss.getMaxHp();
			currentHpWidth = (int)((gameFrame.getWidth()/2)* hpRatio);
		    g.setColor(Color.RED);
		    g.fillRect(400, 100, currentHpWidth, 20);

		}
	}
}
