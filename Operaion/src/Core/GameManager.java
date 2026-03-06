package Core;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

import Object.Exp;
import Object.HealPack;
import entity.Enemy;
import entity.EnemyBoss;
import entity.EnemyElite;
import entity.Player;
import map.GameMap;
import system.CollisionManager;
import system.QuadeTree;
import system.SpawnManager;
import system.UpgradeManager;
import view.GameFrame;
import view.GamePanel;
import view.GameUI;
import view.GameUI.UpgradeButton;
import weapon.Bullet;
import weapon.Spirit;
import weapon.Weapon; 

public class GameManager implements ActionListener, KeyListener, MouseListener, MouseMotionListener {
	// 게임 상태 및 엔진
    private final ArrayList<String> gameStateList = new ArrayList<>(Arrays.asList("Game Start", "Game Pause", "Game Exit"));
    private String gameState;
    private Timer loopTimer;
    private GameTimer gameTimer;
    private double deltaTime;

    // 핵심 객체
    private GameFrame gameFrame;
    private GamePanel gamePanel;
    private GameMap map;
    private Camera camera;
    private GameUI ui;

    // 엔티티 및 매니저
    private Player player;
    private Spirit spirit;
    private SpawnManager spawnManager;
    private CollisionManager collisionManager;
    private UpgradeManager upgradeManager;
    private QuadeTree quadeTree;

    // 리스트 (적, 아이템, 투사체)
    private ArrayList<Enemy> enemys = new ArrayList<>();
    private ArrayList<EnemyElite> eliteList = new ArrayList<>();
    private ArrayList<Exp> exps = new ArrayList<>();
    private ArrayList<HealPack> healPackList = new ArrayList<>();
    
    // 검색 및 삭제용 임시 리스트
    private ArrayList<Enemy> searchEnemy = new ArrayList<>();
    private ArrayList<Exp> searchExp = new ArrayList<>();
    private ArrayList<Enemy> removeEnemyList = new ArrayList<>();
    private ArrayList<Bullet> removeBulletList = new ArrayList<>();
    private ArrayList<Exp> removeExpList = new ArrayList<>();
    private ArrayList<HealPack> removeHealPackList = new ArrayList<>();

    // 보스 관련 변수
    private EnemyBoss enemyBoss;
    private boolean isEnemyBossALive = false;

    // 시스템 변수
    private double mouseX, mouseY;
    private double eliteCoolTimer, eliteCoolTime = 5.0;
    private Exp exp; // 데이터 참조용
    private boolean optionUi = false, levelUpUi = false, upgradeStatusUi = false;
    
	public GameManager(GamePanel panel, GameFrame gameFrame) {
		// 게임 상태 초기화
		this.gameFrame = gameFrame;
		gamePanel = panel;
		gameState = gameStateList.get(0);
		
		// 게임 시스템 초기화
		loopTimer = new Timer(16, this);
        gameTimer = new GameTimer();
        map = new GameMap(gameFrame.getScreenWidth(), gameFrame.getScreenHeight());
        camera = new Camera(gameFrame.getScreenWidth(), gameFrame.getScreenHeight(), map);
        upgradeManager = new UpgradeManager();
        quadeTree = new QuadeTree(0, 0, map.getEnd(), map.getEnd(), 0);
        collisionManager = new CollisionManager(quadeTree);
        spawnManager = new SpawnManager(gameFrame.getScreenWidth(), gameFrame.getScreenHeight(), camera);
        ui = new GameUI(this, gameFrame, gamePanel);
        
        // 엔티티 초기화
        player = new Player(100, 200, gameFrame.getScreenWidth(), gameFrame.getScreenHeight(), upgradeManager, this);
        spirit = new Spirit(player, gameFrame.getScreenWidth(), gameFrame.getScreenHeight(), 500, quadeTree, camera);
        exp = new Exp(10, 10, 10, 10);
        eliteCoolTimer = eliteCoolTime;
	}
	
	// 메인 루프
	public void startGameLoop() {
		loopTimer.start();
		gameState = gameStateList.get(0);
	}
	public void update() {
		deltaTime = gameTimer.update();
		if(gameState == gameStateList.get(0)) {
			updateAll(deltaTime);
		}
	}
	public void updateAll(double deltaTime) {
		if(gameTimer.getTotalTime() >= 10) {
			if(!isEnemyBossALive) {
				isEnemyBossALive = true;
				enemyBoss = spawnManager.getEnemyBoss(player);
			}
			if(isEnemyBossALive) {
				enemyBoss.update(deltaTime);
				if((enemyBoss.getSkill() == 1)) {
					if(enemyBoss.isSkill()) {
						player.curseSpeed();
					}
					else {
						if(player.isCurse()) {
							player.recoverSpeed();
						}
					}
				}
				else if(enemyBoss.getSkill() == 0) {
					if(enemyBoss.isSkill()) {
						if(!player.isDirectionCurse()) {
							player.curseDirection();
						}
					}
					else {
						if(player.isDirectionCurse()) {
							player.recoverDirection();
						}
					}
				}
			}
		}
		player.update(deltaTime, quadeTree, mouseX, mouseY);
		camera.update(player);
		eliteCoolTimer -= deltaTime;
		spawnManager.update(gameTimer);
		if(eliteCoolTimer <= 0.0) {
			eliteCoolTimer = eliteCoolTime;
			eliteList.add(spawnManager.getEnemyElite(player));
		}
		for(EnemyElite elite :eliteList) {
			elite.update(deltaTime);
		}
		if(enemys.size() < 300) {
			enemys.add(spawnManager.getEnemy(player));
		}
		
		for (Enemy enemy : enemys) {
	        enemy.update(deltaTime);
		}
		
		spirit.update(deltaTime, this);
		checkCollisions();
	}
	
	// 충돌 처리
	public void checkCollisions() {
		removeEnemyList.clear();
		removeBulletList.clear();
		removeExpList.clear();
		quadeTree.clear();
		for(Enemy enemy : enemys) {
			quadeTree.insertEnemy(enemy);
		}
		for(Enemy elite : eliteList) {
			quadeTree.insertEnemy(elite);
		}
		if(isEnemyBossALive) quadeTree.insertEnemy(enemyBoss);
		for(Exp exp : exps) {
			quadeTree.insertExp(exp);
		}

		quadeTree.enemySearchTarget(searchEnemy, player.getWorldX() - player.getHitBoxWidth(), player.getWorldY() - player.getHitBoxHeight(), player.getHitBoxWidth() * 3, player.getHitBoxHeight() * 3);
		for(Enemy enemy : searchEnemy) {
			if(collisionManager.isCollisionsEntity(player, enemy)) {
				if(player.getInvulnTimer() > 0.0) {
					continue;
				}
				if(!(player.takeDamage(enemy.getDamage()))) {
					gameState = gameStateList.get(2);
					gameFrame.switchPanel(gameFrame.getGameOver());
					return;
				}
				else {
					collisionManager.resolveCollision(player, enemy);
				}
			}
		}
		searchEnemy.clear();
		if(isEnemyBossALive && collisionManager.isCollisionsEntity(player, enemyBoss)) {
			if(player.getInvulnTimer() <= 0.0) {
				if(!(player.takeDamage(enemyBoss.getDamage()))) {
					gameState = gameStateList.get(2);
					gameFrame.switchPanel(gameFrame.getGameOver());
					return;
				}
				else {
					collisionManager.resolveCollision(player, enemyBoss);
				}
			}
		}
		for (int i = 0; i < enemys.size(); i++) {
		    Enemy enemy1 = enemys.get(i);
			quadeTree.enemySearchTarget(searchEnemy, enemy1.getWorldX() - enemy1.getHitBoxWidth(), enemy1.getWorldY() - enemy1.getHitBoxHeight(), enemy1.getHitBoxWidth() * 3, enemy1.getHitBoxHeight() * 3);
	        for (Enemy enemy2 : searchEnemy) { 
	        	if (enemys.indexOf(enemy2) <= i) continue;
	            if (collisionManager.isCollisionsEntity(enemy1, enemy2)) collisionManager.resolveCollision(enemy1, enemy2);
	        }
	        searchEnemy.clear();
	    }
		
		for(Weapon weapon : player.getWeaponList()) {
			for(Bullet bullet : weapon.getBulletList()) {
				quadeTree.enemySearchTarget(searchEnemy, bullet.getWorldX() - bullet.getHitBoxWidth(), bullet.getWorldY() - bullet.getHitBoxHeight(), bullet.getHitBoxWidth() * 3, bullet.getHitBoxHeight() * 3);
				for(Enemy enemy : searchEnemy) {
					if(collisionManager.isCollisionsBullet(bullet, enemy)) {
						if(!(enemy.takeDamage(bullet.getDamage()))){
							removeEnemyList.add(enemy);
							exps.add(new Exp(enemy.getWorldX(), enemy.getWorldY(), gameFrame.getScreenWidth(), gameFrame.getScreenHeight()));
						}
						removeBulletList.add(bullet);
						break;
					}
				}
				searchEnemy.clear();
				enemys.removeAll(removeEnemyList);
				if(isEnemyBossALive) {
					if(collisionManager.isCollisionsBullet(bullet, enemyBoss)) {
						removeBulletList.add(bullet);
						if(enemyBoss.takeDamage(bullet.getDamage())){
							gameState = gameStateList.get(2);
							gameFrame.switchPanel(gameFrame.getGameClear());
						}
					}
				}
				for(EnemyElite elite :eliteList) {
					if(collisionManager.isCollisionsBullet(bullet, elite)) {
						if(!(elite.takeDamage(bullet.getDamage()))){
							removeEnemyList.add(elite);
							if(healPackList.size() > 3) {
								exps.add(new Exp(elite.getWorldX(), elite.getWorldY(), gameFrame.getScreenWidth(), gameFrame.getScreenHeight()));
							}
							else {
								healPackList.add(new HealPack(elite.getWorldX(), elite.getWorldY(), gameFrame.getScreenWidth(), gameFrame.getScreenHeight()));
							}
						}
						removeBulletList.add(bullet);
						break;
					}
				}
				eliteList.removeAll(removeEnemyList);
			}
			weapon.getBulletList().removeAll(removeBulletList);
		}
		for(HealPack healPack : healPackList) {
			if(player.getCurrentHp() < player.getMaxHp() && collisionManager.isCollisionsHealPack(healPack, player)) {
				player.Healing(healPack.getHeal());
				removeHealPackList.add(healPack);
			}
		}
		healPackList.removeAll(removeHealPackList);
		removeHealPackList.clear();
		
		for(Weapon weapon : player.getWeaponList()) {
			weapon.getBulletList().removeAll(removeBulletList);
		}
		if (removeEnemyList.contains(spirit.getTarget())) {
		    spirit.targetOff();
		}
		enemys.removeAll(removeEnemyList);
		eliteList.removeAll(removeEnemyList);
		removeEnemyList.clear();
		quadeTree.expSearchTarget(searchExp, player.getWorldX() - player.getHitBoxWidth(), player.getWorldY() - player.getHitBoxHeight(), player.getHitBoxWidth() * 3, player.getHitBoxHeight() * 3);
		for(Exp exp : searchExp) {
			if(collisionManager.isCollisionsExp(player, exp)) {
				player.takeExp(exp.getValue());
				removeExpList.add(exp);
			}
		}
		exps.removeAll(removeExpList);
		searchExp.clear();
		
		quadeTree.enemySearchTarget(searchEnemy, spirit.getWorldX() - spirit.getHitBoxWidth(), spirit.getWorldY() - spirit.getHitBoxHeight(), spirit.getHitBoxWidth() * 3, spirit.getHitBoxHeight() * 3);
		for(Enemy enemy : searchEnemy) {
			if (collisionManager.isCollisionsSpirit(spirit, enemy)) {
				if(spirit.getTarget() == enemy) {
					spirit.targetOff();
				}
				if(!(enemy.takeDamage(spirit.getDamage()))) {
					removeEnemyList.add(enemy);
					exps.add(new Exp(enemy.getWorldX(), enemy.getWorldY(), gameFrame.getScreenWidth(), gameFrame.getScreenHeight()));
				}
			}
		}
		enemys.removeAll(removeEnemyList);
		removeEnemyList.clear();
		
		if(spirit.getSpiritMode() == "RECALL") {
			if (collisionManager.isCollisionsSpirit(spirit, player)) {
				spirit.recallOff(this);
			}
		}
		if(isEnemyBossALive && (collisionManager.isCollisionsSpirit(spirit, enemyBoss))) {
			if(spirit.getTarget() == enemyBoss) {
				spirit.targetOff();
			}
			if(enemyBoss.takeDamage(spirit.getDamage())){
				gameState = gameStateList.get(2);
				gameFrame.switchPanel(gameFrame.getGameClear());
			}
		}

	}
	
	// 반환 메서드
	// 보스 상태 반환
	public EnemyBoss getEnemyBoss() {
		return enemyBoss;
	}
	public boolean isBossAlive() {
		return isEnemyBossALive;
	}
	// 게임 상태 반환
    public String getGameState() {
    	return gameState;
    }
    // 게임 시간 반환
	public double getTotalTimer() {
        return gameTimer.getTotalTime();
    }
	
	// 플레이어 레벨업 메서드
	public void PlayerLevelUp() {
		player.levelUp();
		levelUpUi = true;
		gameState = gameStateList.get(1);
		ui.UpgradeSelectionUI(upgradeManager);
	}
	
	// 선택된 증강 전송 메서드
    public void UpgradeSelection(UpgradeButton upgradeButton) {
		switch (upgradeButton.getupgrade().getCategory()) {
			case RIFLE:
				player.getWeaponList().get(0).applyUpgrade(upgradeButton.getupgrade());
				break;
			case SHOTGUN:
				player.getWeaponList().get(1).applyUpgrade(upgradeButton.getupgrade());
				break;
			case PLAYER:
				player.applyUpgrade(upgradeButton.getupgrade());
				break;
			case UTILITY:
				for(Exp exp : exps) exp.applyUpgrade(upgradeButton.getupgrade());
				break;
		}
		gamePanel.remove(ui.getUpgradePanel());
		levelUpUi = false;
		gameState = gameStateList.get(0);
		gamePanel.revalidate();
		gamePanel.repaint();
    }

	// 타이머 관련 액션리스너
	public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loopTimer) {
            update();
            gamePanel.repaint();
        }
	}
	
	// 키 리스너
	public void keyPressed(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_W) player.setKeyStatus(KeyEvent.VK_W, true);
		if(e.getKeyCode() == KeyEvent.VK_S) player.setKeyStatus(KeyEvent.VK_S, true);
		if(e.getKeyCode() == KeyEvent.VK_A) player.setKeyStatus(KeyEvent.VK_A, true);
		if(e.getKeyCode() == KeyEvent.VK_D) player.setKeyStatus(KeyEvent.VK_D, true);
		
		if(e.getKeyCode() == KeyEvent.VK_SPACE) player.dash();

		if(e.getKeyCode() == KeyEvent.VK_1) {
			player.switchWeapon(1);
		}
		if(e.getKeyCode() == KeyEvent.VK_2) {
			player.switchWeapon(2);
		}
		if(e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			if(!optionUi && !upgradeStatusUi) {
				optionUi = true;
				gameState = gameStateList.get(1);
				ui.optionUI();
			}
			else if(optionUi && !upgradeStatusUi){
				optionUi = false;
				gamePanel.remove(ui.getOptionPanel());
				gameState = gameStateList.get(0);
				gamePanel.requestFocusInWindow();
				gamePanel.revalidate();
				gamePanel.repaint();
			}
			else if(upgradeStatusUi) {
				upgradeStatusUi = false;
				gamePanel.remove(ui.getUpgradeStatusPanel());
				gameState = gameStateList.get(0);
				gamePanel.requestFocusInWindow();
				gamePanel.revalidate();
				gamePanel.repaint();
				
			}
		}
	}
	public void keyReleased(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_W) player.setKeyStatus(KeyEvent.VK_W, false);
		
		if(e.getKeyCode() == KeyEvent.VK_S) player.setKeyStatus(KeyEvent.VK_S, false);
			
		if(e.getKeyCode() == KeyEvent.VK_A) player.setKeyStatus(KeyEvent.VK_A, false);
		
		if(e.getKeyCode() == KeyEvent.VK_D) player.setKeyStatus(KeyEvent.VK_D, false);
	}
	public void keyTyped(KeyEvent e) {

	}
	
	// 마우스 리스너
	public void mousePressed(MouseEvent e) {
		if(gameState == gameStateList.get(0)) {
			player.changeAutoFire();
			mouseX = e.getX() + camera.getWorldX();
	        mouseY = e.getY() + camera.getWorldY();
		}
		else if(gameState == gameStateList.get(1)) {
			if(levelUpUi) {
				for(UpgradeButton button : ui.getUpgradeList()) {
					if(e.getSource() == button) {
						UpgradeSelection(button);
						break;
					}
				}
			}	
			if(optionUi) {
				ArrayList<JButton> buttonList = ui.getOptionList();
				if(e.getSource() == buttonList.get(0)) {
					gameState = gameStateList.get(2);
					gameFrame.switchPanel(gameFrame.getMainMenu());
				}
				if(e.getSource() == buttonList.get(1)) {
					optionUi = false;
					gamePanel.remove(ui.getOptionPanel());
					gamePanel.revalidate();
					upgradeStatusUi = true;
					ui.upgradeStatusUI(upgradeManager.getAllUpgradeList(), player, exp);
				}
				if(e.getSource() == buttonList.get(2)) {
					optionUi = false;
					gamePanel.remove(ui.getOptionPanel());
					gameState = gameStateList.get(0);
					gamePanel.requestFocusInWindow();
					gamePanel.revalidate();
					gamePanel.repaint();
				}
			}
		}
	}
	public void mouseReleased(MouseEvent e) {
		player.changeAutoFire();
		mouseX = e.getX() + camera.getWorldX();
        mouseY = e.getY() + camera.getWorldY();

	}
	public void mouseClicked(MouseEvent e) {}
	public void mouseEntered(MouseEvent e) {}
	public void mouseExited(MouseEvent e) {}
	public void mouseMoved(MouseEvent e) {}
	public void mouseDragged(MouseEvent e) {
		if(!player.isAutoFire()) {
			mouseX = e.getX() + camera.getWorldX(); 
		    mouseY = e.getY() + camera.getWorldY();
		}
	}
	
	// 렌더링 메서드
	public void draw(Graphics g) {
		map.draw(g, camera);
		player.draw(g, camera);
		quadeTree.enemySearchTarget(searchEnemy, camera.getWorldX() - 50, camera.getWorldY() - 50, gameFrame.getScreenWidth() + 100, gameFrame.getScreenHeight() + 100);
		for (Enemy enemy : searchEnemy) {
	        enemy.draw(g, camera);
	    }
		searchEnemy.clear();
		quadeTree.expSearchTarget(searchExp, camera.getWorldX() - 50, camera.getWorldY() - 50, gameFrame.getScreenWidth() + 100, gameFrame.getScreenHeight() + 100);
		for (Exp exp : searchExp) {
			 exp.draw(g, camera);
	    }
		searchExp.clear();
		spirit.draw(g, camera);
		if(isEnemyBossALive) {
			enemyBoss.draw(g, camera);
		}
		for(EnemyElite elite :eliteList) {
			elite.draw(g, camera);
		}
		for(HealPack healPack : healPackList) {
			healPack.draw(g, camera);
		}
		ui.draw(g, camera, player, gameTimer, enemyBoss);		
	}
}