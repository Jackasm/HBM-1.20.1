package com.hbm.tileentity.machine;

import java.util.Random;

/** Клиентская кинематика эталона 1.7.10; не влияет на серверный рецепт. */
public class AssemblyMachineAnimation {
    public final AssemblerArm[] arms = {new AssemblerArm(), new AssemblerArm()};
    public double ring, prevRing, ringTarget, ringSpeed;
    private int ringDelay;
    private final Random random = new Random();
    public boolean strike, ringStarted;
    public void tick(boolean running) {
        strike = false; ringStarted = false;
        for (var arm : arms) {
            arm.updateInterp();
            if (running) arm.updateArm(); else arm.returnToNullPos();
            strike |= running && arm.prevAngles[3] != arm.angles[3] && arm.angles[3] == -0.75;
        }
        prevRing = ring;
        if (!running) return;
        if (ring != ringTarget) {
            double delta = ringTarget - ring;
            ring += Math.copySign(Math.min(Math.abs(delta), ringSpeed), delta);
            if (ring == ringTarget) {
                double sub = ringTarget >= 360 ? -360 : 360;
                ringTarget += sub; ring += sub; prevRing += sub;
                ringDelay = 20 + random.nextInt(21);
            }
        } else if (--ringDelay <= 0) {
            ringTarget += (random.nextDouble() * 2 - 1) * 135;
            ringSpeed = 10 + random.nextDouble() * 5;
            ringStarted = true;
        }
    }
	public static class AssemblerArm {

		public double[] angles = new double[4];
		public double[] prevAngles = new double[4];
		public double[] targetAngles = new double[4];
		public double[] speed = new double[4];

		Random rand = new Random();
		ArmActionState state = ArmActionState.ASSUME_POSITION;
		int actionDelay = 0;

		public static enum ArmActionState {
			ASSUME_POSITION,
			EXTEND_STRIKER,
			RETRACT_STRIKER
		}

		public AssemblerArm() {
			this.resetSpeed();
		}

		private void updateInterp() {
			for(int i = 0; i < angles.length; i++) {
				prevAngles[i] = angles[i];
			}
		}

		private void returnToNullPos() {
			for(int i = 0; i < 4; i++) this.targetAngles[i] = 0;
			for(int i = 0; i < 3; i++) this.speed[i] = 3;
			this.speed[3] = 0.25;
			this.state = ArmActionState.RETRACT_STRIKER;

			this.move();
		}

		private void resetSpeed() {
			speed[0] = 15;
			speed[1] = 15;
			speed[2] = 15;
			speed[3] = 0.5;
		}

		public void updateArm() {
			resetSpeed();

			if(actionDelay > 0) {
				actionDelay--;
				return;
			}

			switch(state) {

			case ASSUME_POSITION:
				if(move()) {
					actionDelay = 2;
					state = ArmActionState.EXTEND_STRIKER;
					targetAngles[3] = -0.75D;
				}
				break;
			case EXTEND_STRIKER:
				if(move()) {
					state = ArmActionState.RETRACT_STRIKER;
					targetAngles[3] = 0D;
				}
				break;
			case RETRACT_STRIKER:
				if(move()) {
					actionDelay = 2 + rand.nextInt(5);
					chooseNewArmPoistion();
					state = ArmActionState.ASSUME_POSITION;
				}
				break;

			}
		}

		private double[][] pos = new double[][] {
			{45, -15, -5},
			{15, 15, -15},
			{25, 10, -15},
			{30, 0, -10},
			{70, -10, -25},
		};

		public void chooseNewArmPoistion() {
			int chosen = rand.nextInt(pos.length);
			this.targetAngles[0] = pos[chosen][0];
			this.targetAngles[1] = pos[chosen][1];
			this.targetAngles[2] = pos[chosen][2];
		}

		private boolean move() {
			boolean didMove = false;

			for(int i = 0; i < angles.length; i++) {
				if(angles[i] == targetAngles[i])
					continue;

				didMove = true;

				double angle = angles[i];
				double target = targetAngles[i];
				double turn = speed[i];
				double delta = Math.abs(angle - target);

				if(delta <= turn) {
					angles[i] = targetAngles[i];
					continue;
				}

				if(angle < target) {
					angles[i] += turn;
				} else {
					angles[i] -= turn;
				}
			}

			return !didMove;
		}

		public double[] getPositions(float interp) {
			return new double[] {
					(this.prevAngles[0] + (this.angles[0] - this.prevAngles[0]) * interp),
					(this.prevAngles[1] + (this.angles[1] - this.prevAngles[1]) * interp),
					(this.prevAngles[2] + (this.angles[2] - this.prevAngles[2]) * interp),
					(this.prevAngles[3] + (this.angles[3] - this.prevAngles[3]) * interp)
			};
		}
	}

}
