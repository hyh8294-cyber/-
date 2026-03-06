package Core;

public class GameTimer {
	private long lastTime; // 나노초 단위
	private final long NANO_PER_SECOND = 1_000_000_000L; // 1나노초
	private double totalTime, deltaTime; // 초 단위
	private int second, minute; // 시간 단위
	
	public GameTimer(){
		totalTime = 0;
		second = 0;
		minute = 0;
		lastTime = System.nanoTime();
	}
	
	// 타이머 업데이트
	public double update(){
		long currentTime = System.nanoTime();
		long remainTime = currentTime - lastTime;

		deltaTime = (double)remainTime / NANO_PER_SECOND;
		lastTime = currentTime;
		totalTime += deltaTime;
		return deltaTime;
	}
	
	// 반환 메서드
	public double getDeltaTime() {
		return deltaTime;
	}
	public double getTotalTime() {
		return totalTime;
	}
	public String changeTimetoString() {
		second = (int)totalTime % 60;
		minute = (int)totalTime / 60;
		return (String)(minute + ":" + second);
	}
}
