package Core;

import entity.Player;
import map.GameMap;

public class Camera {
	private double worldX, worldY;
	private int screenWidth, screenHeight;
    private int mapEnd;
    private int playerHitBox = 32;
    
    public Camera(int screenWidth, int screenHeight, GameMap gameMap) {
    	this.screenWidth = screenWidth;
    	this.screenHeight = screenHeight;
        mapEnd = gameMap.getEnd();
    }
    
    // 카메라 업데이트
	public void update(Player player){
		worldX = (player.getWorldX() + (playerHitBox / 2.0)) - (screenWidth / 2.0);
		worldY = (player.getWorldY() + (playerHitBox / 2.0)) - (screenHeight / 2.0);
	}
	
	// 반환 메서드
	public double getWorldX() {
        return worldX;
    }
    public double getWorldY() {
        return worldY;
    }
	public int getScreenWidth() {
		return screenWidth;
	}
	public int getScreenHeight() {
		return screenHeight;
	}

}
