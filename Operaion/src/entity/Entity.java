package entity;

import java.awt.image.BufferedImage;

public abstract class Entity {
	// 그래픽 및 이미지
    protected BufferedImage image;

    // 상태 및 능력치
    protected double currentHp, maxHp, speed;
    protected boolean isAlive;

    // 엔티티 상태
    protected double worldX, worldY;
    protected int hitBoxWidth, hitBoxHeight;
    
    // 맵 크기
    protected final int mapEnd = 100 * 32;
    
	Entity(){
		isAlive = true;
	}

	// 엔티티 충돌 후 넉백
	public void knockback(double knockbackX, double knockbackY) {
		if(worldX + knockbackX < 0) worldX = 0;
		else if(worldX + knockbackX > mapEnd - hitBoxWidth) worldX = mapEnd - hitBoxWidth;
		else worldX += knockbackX;
		
		if(worldY + knockbackY < 0) worldY = 0;
		else if(worldY + knockbackY > mapEnd - hitBoxHeight) worldY = mapEnd - hitBoxHeight;
		else worldY += knockbackY;
	}

	// 반환 메서드
	public double getWorldX() {
		return worldX;
	}
	public double getWorldY() {
		return worldY;
	}
	public int getHitBoxWidth() {
		return hitBoxWidth;
	}
	public int getHitBoxHeight() {
		return hitBoxHeight;
	}
}
