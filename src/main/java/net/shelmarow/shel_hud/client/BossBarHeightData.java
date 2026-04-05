package net.shelmarow.shel_hud.client;

import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BossBarHeightData {
    //流程
    //在开头插入mixin，每帧同步数据表，如果有未记录的数据，则进行更新
    //在抵达 j += event.getIncrement();时检查缓存数据，是否包含该BOSS bar的高度数据
    //如果不包含进行记录，并在下一帧进行运用
    private final static Map<UUID, BossHeightData> BOSS_BAR_HEIGHT_MAP = Maps.newHashMap();

    public static void updateMap(Set<UUID> bossBarSet){
        //删除已经不存在的BOSS数据
        if(!BOSS_BAR_HEIGHT_MAP.isEmpty()){
            for(UUID uuid: new ArrayList<>(BOSS_BAR_HEIGHT_MAP.keySet())){
                if(!bossBarSet.contains(uuid)){
                    BOSS_BAR_HEIGHT_MAP.remove(uuid);
                }
            }
        }

        //添加未记录的BOSS数据，设置为待记录状态
        if(!bossBarSet.isEmpty()){
            for(UUID uuid: bossBarSet){
                if(!BOSS_BAR_HEIGHT_MAP.containsKey(uuid)){
                    BOSS_BAR_HEIGHT_MAP.put(uuid, new BossHeightData());
                }
            }
        }
    }

    public static int getHeight(UUID uuid){
        return BOSS_BAR_HEIGHT_MAP.get(uuid).height;
    }

    public static void recordHeight(UUID uuid, int height) {
        BossHeightData data = BOSS_BAR_HEIGHT_MAP.getOrDefault(uuid, new BossHeightData());
        data.recorded = true;
        data.height = height;
        BOSS_BAR_HEIGHT_MAP.put(uuid, data);
    }

    public static boolean isRecorded(UUID uuid){
        BossHeightData data = BOSS_BAR_HEIGHT_MAP.getOrDefault(uuid,new BossHeightData());
        return data.recorded;
    }


    public static class BossHeightData {
        public boolean recorded = false;
        public int height = 0;

        public BossHeightData(){

        }

        public BossHeightData(boolean recorded, int height) {
            this.recorded = recorded;
            this.height = height;
        }
    }


}
