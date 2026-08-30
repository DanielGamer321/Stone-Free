package com.danielgamer321.rotp_sf.util;

import java.util.*;
import java.util.stream.Stream;

import com.danielgamer321.rotp_sf.entity.damaging.projectile.ownerbound.SFUBarrierEntity;
import com.github.standobyte.jojo.util.general.GraphAdjacencyList;

import net.minecraft.util.math.vector.Vector3d;

public class SFBarriersNet {
	private Map<SFUBarrierEntity, LaunchPoints> placedBarriers = new HashMap<>();
	private GraphAdjacencyList<Vector3d> closePoints = new GraphAdjacencyList<>();
	private double lastShotGap = -1;

	public void tick() {
		Iterator<Map.Entry<SFUBarrierEntity, LaunchPoints>> iter = placedBarriers.entrySet().iterator();
        while (iter.hasNext()) {
            SFUBarrierEntity barrier = iter.next().getKey();
            if (!barrier.isAlive() || barrier.wasRipped()) {
            	onRemoved(barrier);
                iter.remove();
            }
        }
	}
	
	public void add(SFUBarrierEntity barrier) {
		placedBarriers.put(barrier, generateLaunchPoints(barrier));
		onUpdate();
	}

	private LaunchPoints generateLaunchPoints(SFUBarrierEntity entity) {
		Vector3d posA = entity.getOriginPoint(1.0F);
		
		List<Vector3d> shootingPoints = new ArrayList<>();
		shootingPoints.add(posA);

		return new LaunchPoints(shootingPoints);
	}

	private void onRemoved(SFUBarrierEntity barrier) {

		onUpdate();
	}
	
	private void onUpdate() {
		if (lastShotGap > -1) {
			closePoints.clear();
			lastShotGap = -1;
		}
	}
	
	public int getSize() {
		return placedBarriers.size();
	}
    
    public Stream<Vector3d> wasAlertedAt() {
        return placedBarriers.keySet().stream()
                .flatMap(barrier -> barrier.wasAlertedAt().map(point -> Stream.of(point)).orElse(Stream.empty()));
	}

    private class LaunchPoints {
    	private final List<Vector3d> launchPoints;

    	private LaunchPoints(List<Vector3d> launchPoints) {
    		this.launchPoints = launchPoints;
    	}
    }
}
