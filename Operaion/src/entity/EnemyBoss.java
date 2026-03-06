package entity;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

import Core.Camera;

public class EnemyBoss extends Enemy{
	// 보스 스킬
	private double skillCoolTime, skillCoolTimer, skillTime, skillTimer;
	private int skill;
	private boolean isSkill;
	
	// 보스 생존
	private boolean isAlive;
	
	public EnemyBoss(Player player, double speed, double maxHp, double damage, double worldX, double worldY, int screenWidth, int screenHeight){
		super(player, speed, maxHp, damage, worldX, worldY, screenWidth, screenHeight);
		hitBoxWidth = 300;
		hitBoxHeight = 300;
		
		// 스킬
		isSkill = false;
		skillCoolTime = 10.0;
		skillCoolTimer = 0.0;
		skillTime = 7.0;
		skillTimer = 0.0;
		
		// 생존
		isAlive = true;
		
		// 이미지
		try {
			image = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/Boss.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
	}
	
	// 보스 몹 업데이트
	public void update(double deltaTime) {
		skillCoolTimer -= deltaTime;
		if(isSkill) {
			if(skillTimer > 0) {
				skillTimer -= deltaTime;
			}
			else {
				skillOff();
			}
			if(skillCoolTimer <= 0) skillCoolTimer = 0;
		}
		else if(!isSkill && skillCoolTimer <= 0){
			skillOn();
		}
		super.getDirection();
		super.move(directionX, directionY, speed, deltaTime);
	}
	
	// 적대 객체와 충돌
	public boolean takeDamage(double damage) {
		currentHp -= damage;
		if(currentHp <= 0) return true;
		return false;
	}

	// 스킬
	public void skillOff() {
		skillTimer = skillTime;
		isSkill = false;
	}
	public void skillOn() { 
		skillCoolTimer = skillCoolTime;
		skillTimer = skillTime; 
		isSkill = true;
		Random random = new Random();
		skill = random.nextInt(2);
	}
	
	// 반환 메서드
	public double getCurrentHp() {
		return currentHp;
	}
	public double getMaxHp() {
		return maxHp;
	}
	public boolean isSkill() {
		return isSkill;
	}
	public int getSkill() {
		return skill;
	}
	public boolean isAlive() {
		return isAlive;
	}
	
	// 보스몹 렌더링
    public void draw(Graphics g, Camera camera) {
        int screenX = (int)(worldX - camera.getWorldX());
        int screenY = (int)(worldY - camera.getWorldY());

        if (screenX + hitBoxWidth > 0 && screenX < screenWidth && 
                screenY + hitBoxHeight > 0 && screenY < screenHeight) {
                g.drawImage(image, screenX, screenY, hitBoxWidth, hitBoxHeight, null);
        }
    }
}
