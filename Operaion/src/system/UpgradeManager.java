package system;

import java.util.ArrayList;
import java.util.Collections;

public class UpgradeManager {
	public ArrayList<Upgrade> upgradeList;
	
	public UpgradeManager() {
		upgradeList = new ArrayList<>();
		//총 16개 증강
		addUpgrade(Upgrade.UpgradeCategory.RIFLE, Upgrade.Stat.DAMAGE, Upgrade.ValueType.MULTIPLE, "라이플 데미지 증가", "라이플의 데미지를 증강레벨 * 10% 증가시킵니다.", 0.1); 
		addUpgrade(Upgrade.UpgradeCategory.RIFLE, Upgrade.Stat.BULLETMAXSIZE, Upgrade.ValueType.ADD, "라이플 탄창 증가", "라이플의 탄창을 증강레벨 * 10 증가시킵니다.", 10.0);
		addUpgrade(Upgrade.UpgradeCategory.RIFLE, Upgrade.Stat.FIRERATE, Upgrade.ValueType.MULTIPLE, "라이플 발사 속도 향상", "라이플의 발사간 시간을 증강레벨 * 10% 감소시킵니다.", 0.1);
		addUpgrade(Upgrade.UpgradeCategory.RIFLE, Upgrade.Stat.RELOADTIME, Upgrade.ValueType.MULTIPLE, "라이플 재장전 시간 감소", "라이플의 재장전 시간을 증강레벨 * 10% 감소시킵니다.", 0.1);

		addUpgrade(Upgrade.UpgradeCategory.SHOTGUN, Upgrade.Stat.DAMAGE, Upgrade.ValueType.MULTIPLE,  "샷건 데미지 증가", "샷건의 데미지를 증강레벨 * 15% 증가시킵니다.", 0.15);
        addUpgrade(Upgrade.UpgradeCategory.SHOTGUN, Upgrade.Stat.BULLETMAXSIZE, Upgrade.ValueType.ADD, "샷건 탄창 증가", "샷건의 탄창을 증강레벨 * 5 증가시킵니다.", 5.0);
        addUpgrade(Upgrade.UpgradeCategory.SHOTGUN, Upgrade.Stat.FIRERATE, Upgrade.ValueType.MULTIPLE, "샷건 발사 속도 향상", "샷건의 발사간 시간을 증강레벨 * 10% 감소시킵니다.", 0.1);
		addUpgrade(Upgrade.UpgradeCategory.SHOTGUN, Upgrade.Stat.RELOADTIME, Upgrade.ValueType.MULTIPLE, "샷건 재장전 시간 감소", "샷건의 재장전 시간을 증강레벨 * 10% 감소시킵니다.", 0.1);

		addUpgrade(Upgrade.UpgradeCategory.PLAYER, Upgrade.Stat.SPEED, Upgrade.ValueType.MULTIPLE, "플레이어 이동 속도 증가", "플레이어의 이동 속도를 증강레벨 * 10% 증가시킵니다.", 0.1);
		addUpgrade(Upgrade.UpgradeCategory.PLAYER, Upgrade.Stat.MAXHP, Upgrade.ValueType.ADD, "최대 체력 증가", "플레이어의 최대 체력을 증강레벨 * 5 증가시킵니다.", 5.0);
        addUpgrade(Upgrade.UpgradeCategory.PLAYER, Upgrade.Stat.INVULNDURATION, Upgrade.ValueType.MULTIPLE, "기본 무적 시간 증가", "피격 후 기본 무적 시간을 증강레벨 * 10% 증가시킵니다.", 0.1); 
		addUpgrade(Upgrade.UpgradeCategory.PLAYER, Upgrade.Stat.DASH_SPEED, Upgrade.ValueType.MULTIPLE, "대쉬 속도 증가", "플레이어의 대쉬 속도를 증강레벨 * 10% 증가시킵니다.", 0.1);
		addUpgrade(Upgrade.UpgradeCategory.PLAYER, Upgrade.Stat.DASHCOOLMAX, Upgrade.ValueType.MULTIPLE, "대쉬 쿨타임 감소", "플레이어의 대쉬 쿨타임을 증강레벨 * 10% 감소시킵니다.", 0.1);

        addUpgrade(Upgrade.UpgradeCategory.UTILITY, Upgrade.Stat.EXPVALUE, Upgrade.ValueType.MULTIPLE, "경험치 획득량 증가", "획득 경험치량을 증강레벨 * 5% 증가시킵니다.", 0.05);
        addUpgrade(Upgrade.UpgradeCategory.UTILITY, Upgrade.Stat.EXPRADIUS, Upgrade.ValueType.ADD, "경험치 획득 범위 증가", "경험치 획득 범위를 증강레벨 * 0.5 증가시킵니다.", 1);
        addUpgrade(Upgrade.UpgradeCategory.UTILITY, Upgrade.Stat.EXPCOUNT, Upgrade.ValueType.ADD, "경험치 구슬 갯수 증가", "경험치 구슬의 갯수를 증강레벨 * 10 증가시킵니다.", 10);
	}
	
	// 증강 추가
	private void addUpgrade(Upgrade.UpgradeCategory category, Upgrade.Stat stat, Upgrade.ValueType type, String displayname, String description, double baseValue) {
		upgradeList.add(new Upgrade(category, stat, type, displayname, description, baseValue));
	}
	
	// 증강 리스트 반환
	public ArrayList<Upgrade> getAllUpgradeList() {
		return upgradeList;
	}
	
	// 레벨업 시 3개 증강 선택 후 반환
	public ArrayList<Upgrade> getUpgradeList(int num) {
		ArrayList<Upgrade> availableUpgrades = new ArrayList<>();
		
		for (Upgrade upgrade : upgradeList) {
	        // 현재 레벨이 최대 레벨보다 작을 때만 (만렙이 아닐 때만) 추가
	        if ((upgrade.getCurrentLevel() < upgrade.getMaxLevel()) && !(upgrade.getStat() == Upgrade.Stat.EXPCOUNT)) {
	            availableUpgrades.add(upgrade);
	        }
	    }
		// 리스트 크기가 3보다 작다면 예외 증강 추가
		if(availableUpgrades.size() <= num) {
			int count = num - availableUpgrades.size();
			while(count > 0) {
				availableUpgrades.add(upgradeList.get(upgradeList.size()-1));
			}
		}
		
		// 증강 섞음
		Collections.shuffle(availableUpgrades);
		
		// 앞에서부터 3개 리스트로 만들어서 반환
		return new ArrayList<>(availableUpgrades.subList(0, 3));
	}
}
