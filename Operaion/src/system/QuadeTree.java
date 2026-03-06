package system;

import java.util.ArrayList;

import Object.Exp;
import entity.Enemy;
import entity.Player;
import weapon.Bullet;

public class QuadeTree{
	// 최대 깊이, 용량 초기화
    private static final int MAX_DEPTH = 5;
    private static final int CAPACITY = 4;

    // 노드 정보
    private double worldX, worldY;
    private double sectorWidth, sectorHeight;
    private double halfWidth, halfHeight;
    private int sectorLevel;

    // 현재 노드 각 저장 리스트
    private ArrayList<Enemy> enemyList = new ArrayList<>();;
    private ArrayList<Exp> expList = new ArrayList<>();;
    private ArrayList<QuadeTree> childrenList = new ArrayList<>(4);
	// 자식 => 0 : 북서, 1 : 북동, 2 : 남서, 3: 남동
    
    // 플레이어 참조
	private Player player;

	public QuadeTree(double worldX, double worldY, double width, double height, int level) {
		// 현재 노드 크기
		sectorWidth = width;
		sectorHeight = height;
		
		// 깊이
		sectorLevel = level;
		
		// 맵 좌표
		this.worldX = worldX;
		this.worldY = worldY;
		
		// 자식 노드 크기
		halfWidth = sectorWidth/2;
		halfHeight = sectorHeight/2;
	}
	
	// 노드 리스트에 저장
	public void insertEnemy(Enemy enemy) {
		double enemyX = enemy.getWorldX();
	    double enemyY = enemy.getWorldY();
	    
	    if (enemyX < worldX || enemyX >= worldX + sectorWidth || enemyY < worldY || enemyY >= worldY + sectorHeight) return; 
	    
		if(childrenList.size() <= 0) {
			enemyList.add(enemy);
			checkCapacity();
		}
		else {
			childrenList.get(getIndex(enemy.getWorldX(), enemy.getWorldY())).insertEnemy(enemy);
		}
	}
	public void insertExp(Exp exp) {
		double expX = exp.getWorldX();
	    double expY = exp.getWorldY();
	    

	    if (expX < worldX || expX >= worldX + sectorWidth || expY < worldY || expY >= worldY + sectorHeight) return; 
	    
		if(childrenList.size() <= 0) {
			expList.add(exp);
			checkCapacity();
		}
		else {
			childrenList.get(getIndex(exp.getWorldX(), exp.getWorldY())).insertExp(exp);
		}
	}
	
	// 용량 검사
	public void checkCapacity() {
		if((enemyList.size() > CAPACITY) || (expList.size() > CAPACITY)) {
			if(sectorLevel != 5) {
				subDivide();
				reinsertObjects();
			}
		}
	}
	
	// 어떤 자식 노드에 삽입할지 정함(좌표 기반)
	public int getIndex(double targetWorldX, double targetWorldY) {
		if((targetWorldX <= worldX + halfWidth) && (targetWorldY <= worldY + halfHeight)) {
			return 0;
		}
		else if ((targetWorldX > worldX + halfWidth) && (targetWorldY <= worldY + halfHeight)) {
			return 1;
		}
		else if ((targetWorldX <= worldX + halfWidth) && (targetWorldY > worldY + halfHeight)) {
			return 2;
		}
		else{
			return 3;
		}
	}
	
	// 자식 노드 생성 
	public void subDivide() {
		childrenList.add(new QuadeTree(worldX, worldY, halfWidth, halfHeight, sectorLevel+1));
		childrenList.add(new QuadeTree(worldX + halfWidth, worldY, halfWidth, halfHeight, sectorLevel+1));
		childrenList.add(new QuadeTree(worldX, worldY + halfHeight, halfWidth, halfHeight, sectorLevel+1));
		childrenList.add(new QuadeTree(worldX + halfWidth, worldY + halfHeight, halfWidth, halfHeight, sectorLevel+1));
	}
	
	// 분할 시 갖고 있던 리스트 정보들 자식 노드로 저장
	public void reinsertObjects() {
		for(Enemy enemy : enemyList) {
			childrenList.get(getIndex(enemy.getWorldX(), enemy.getWorldY())).insertEnemy(enemy);
		}
		for(Exp exp : expList) {
			childrenList.get(getIndex(exp.getWorldX(), exp.getWorldY())).insertExp(exp);
		}
		enemyList.clear(); 
	    expList.clear();
	}
	
	// 범위를 인자로 받고 범위 내 있으면 리스트에 추가
	public void enemySearchTarget(ArrayList<Enemy> returnEnemyList, double searchX, double searchY, double searchWidth, double searchHeight) {
		boolean checkWidth = (searchX + searchWidth > worldX) && (searchX < worldX + sectorWidth);
		boolean checkHeight = (searchY + searchHeight > worldY) &&(searchY < worldY + sectorHeight);
		if (!(checkWidth && checkHeight)) {
	        return; 
	    }
		if (childrenList.isEmpty()) {
			returnEnemyList.addAll(enemyList);
	        return;
	    }
		for(QuadeTree children :childrenList) {
			children.enemySearchTarget(returnEnemyList, searchX, searchY, searchWidth, searchHeight);
		}
	}
	public void expSearchTarget(ArrayList<Exp> returnExpList, double searchX, double searchY, double searchWidth, double searchHeight) {
		boolean checkWidth = (searchX + searchWidth > worldX) && (searchX < worldX +sectorWidth);
		boolean checkHeight = (searchY + searchHeight > worldY) &&(searchY < worldY + sectorHeight);
		if (!(checkWidth && checkHeight)) {
	        return; 
	    }
		if (childrenList.isEmpty()) {
			returnExpList.addAll(expList);
	        return;
	    }
		for(QuadeTree children :childrenList) {
			children.expSearchTarget(returnExpList, searchX, searchY, searchWidth, searchHeight);
		}
	}
	public void spiritSearchEnemy(ArrayList<Enemy> returnEnemyList, double searchX, double searchY, double searchWidth, double searchHeight) {
		boolean checkWidth = (searchX + searchWidth > worldX) && (searchX < worldX + sectorWidth);
		boolean checkHeight = (searchY + searchHeight > worldY) &&(searchY < worldY + sectorHeight);
		if (!(checkWidth && checkHeight)) {
	        return; 
	    }
		if (childrenList.isEmpty() || returnEnemyList.size() < enemyList.size()) {
			returnEnemyList.clear();
			returnEnemyList.addAll(enemyList);
	        return;
	    }
		for(QuadeTree children :childrenList) {
			children.enemySearchTarget(returnEnemyList, searchX, searchY, searchWidth, searchHeight);
		}
	}

	// 분할시 초기화
	public void clear() {
		enemyList.clear();
		expList.clear();
		if(childrenList.size() > 0) {
			for(QuadeTree children :childrenList) {
				children.clear();
			}
			childrenList.clear();
		}
	}
}
