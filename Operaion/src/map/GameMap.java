package map;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

import Core.Camera;
import view.GameFrame;

public class GameMap {
	private int TILE_PER_PIXEL = 32;
	private int MAP_TILE_WIDTH = 100;
	private int MAP_TILE_HEIGHT = 100;
	private int MAP_END = MAP_TILE_WIDTH * TILE_PER_PIXEL;
	private int screenWidth, screenHeight;
	private BufferedImage mapImage, mapOutImage1;
	private int map[][] = new int[MAP_TILE_WIDTH][MAP_TILE_HEIGHT];
	
	public GameMap(int screenWidth, int screenHeight) {
		// 화면 크기
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		
		// 이미지
		try {
			BufferedImage maptileImage = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/tileImage.png"));
            mapImage = maptileImage.getSubimage(0, 269, TILE_PER_PIXEL, TILE_PER_PIXEL);
    		mapOutImage1 = maptileImage.getSubimage(51, 427, 20, 19);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
		
		// 맵 초기화(장애물 추가시)
		for (int i = 0; i < MAP_TILE_HEIGHT; i++) {
	        for (int j = 0; j < MAP_TILE_WIDTH; j++) {
	            map[i][j] = 0; 
	        }
	    }
	}
	
	// 반환 메서드
	public int getEnd() {
		return MAP_END;
	}

	// 맵 렌더링
	public void draw(Graphics g, Camera camera) {
		// 카메라 시작 좌표가 맵에서 상쇄해야 하는 값
	    int offsetX = (int) camera.getWorldX();
	    int offsetY = (int) camera.getWorldY();
	    
	    // 렌더링 시작 좌표(타일) => 카메라 좌표 / 타일 크기
	    int startCol = offsetX / TILE_PER_PIXEL;
	    int startRow = offsetY / TILE_PER_PIXEL;
	    
	    // 렌더링 종료(타일) => 시작 좌표 + 화면 크기(타일로 변환) + 1(여유)
	    int endCol = startCol + (screenWidth / TILE_PER_PIXEL) + 1;
	    int endRow = startRow + (screenHeight / TILE_PER_PIXEL) + 1;
	    
	    //맵 렌더링
	    for(int row = startRow-1; row < endRow; row++) { 
	        for(int col = startCol-1; col < endCol; col++) {
	        	// 타일을 맵 좌표로 변환(타일 시작 좌표)
	            int tileWorldX = col * TILE_PER_PIXEL;
	            int tileWorldY = row * TILE_PER_PIXEL;
	            
	            // 화면에 그릴 위치 => 맵 좌표 - 카메라 좌표
	            int screenX = tileWorldX - offsetX;
	            int screenY = tileWorldY - offsetY;

	            if(row < 0 || row >= MAP_TILE_HEIGHT || col < 0 || col >= MAP_TILE_WIDTH) {
	                g.drawImage(mapOutImage1, screenX, screenY, TILE_PER_PIXEL, TILE_PER_PIXEL, null);
	            
	            } else {
	            	g.drawImage(mapImage, screenX, screenY, TILE_PER_PIXEL, TILE_PER_PIXEL, null);
	            }
	        }
	    }
	}
}