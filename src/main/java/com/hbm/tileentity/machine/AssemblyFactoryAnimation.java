package com.hbm.tileentity.machine;

import java.util.Random;

/** Клиентская кинематика двух манипуляторов на одной каретке. */
public class AssemblyFactoryAnimation {
		
		public AssemblerArm striker;
		public AssemblerArm saw;

		Random rand = new Random();
        private boolean[] didProcess = new boolean[4];
        public boolean slideStarted, cut, strike;
		YuriState state = YuriState.WORKING;
		double slider = 0;
		double prevSlider = 0;
		boolean direction = false;
		int timeUntilReposition;
		
		public AssemblyFactoryAnimation(int group) {
			striker = new AssemblerArm(	group == 0 ? 0 : 3);
			saw = new AssemblerArm(		group == 0 ? 1 : 2).yepThatsASaw();
			timeUntilReposition = 140 + rand.nextInt(161);
		}
		
		public void update(boolean[] active) {
            didProcess = active;
            slideStarted = cut = strike = false;
			this.prevSlider = this.slider;
			
			// Каретка работает, если активна хотя бы одна обслуживаемая линия.
			if(didProcess[striker.recipeIndex] || didProcess[saw.recipeIndex]) switch(state) {
			case WORKING: {
				timeUntilReposition--;
				if(timeUntilReposition <= 0) {
					state = YuriState.RETIRING;
				}
			} break;
			case RETIRING: {
				if(striker.state == ArmState.WAIT && saw.state == ArmState.WAIT) { // Перемещение начинается после парковки обоих манипуляторов.
					state = YuriState.SLIDING;
					direction = !direction;
					slideStarted = true;
				}
			} break;
			case SLIDING: {
				double sliderSpeed = 1D / 10D; // 10 тиков на перемещение
				if(direction) {
					slider += sliderSpeed;
					if(slider >= 1) {
						slider = 1;
						state = YuriState.WORKING;
					}
				} else {
					slider -= sliderSpeed;
					if(slider <= 0) {
						slider = 0;
						state = YuriState.WORKING;
					}
				}
				if(state == YuriState.WORKING) timeUntilReposition = 140 + rand.nextInt(161); // От 7 до 15 секунд
			} break;
			}
			
			striker.updateArm();
			saw.updateArm();
		}
		
		public double getSlider(float interp) {
			return this.prevSlider + (this.slider - this.prevSlider) * interp;
		}
		
		// Кинематика отдельного манипулятора.
		public class AssemblerArm {
			
			public double[] angles = new double[4];
			public double[] prevAngles = new double[4];
			public double[] targetAngles = new double[4];
			public double[] speed = new double[4];
			public double sawAngle;
			public double prevSawAngle;
			public int recipeIndex; // Индекс линии при исходном положении каретки.

			ArmState state = ArmState.REPOSITION;
			int actionDelay = 0;
			boolean saw = false;
			
			public AssemblerArm(int index) {
				this.recipeIndex = index;
				this.resetSpeed();
				this.chooseNewArmPoistion();
			}
			
			public AssemblerArm yepThatsASaw() { this.saw = true; this.chooseNewArmPoistion(); return this; }
			
			private void resetSpeed() {
				speed[0] = 15;	// Шарнир
				speed[1] = 15;	// Рычаг
				speed[2] = 15;	// Поршень
				speed[3] = saw ? 0.125 : 0.5;	// Боёк
			}

			public void updateArm() {
				resetSpeed();
				
				for(int i = 0; i < angles.length; i++) {
					prevAngles[i] = angles[i];
				}
				
				prevSawAngle = sawAngle;
				
				int serviceIndex = recipeIndex;
				if(slider > 0.5) serviceIndex += (serviceIndex % 2 == 0 ? 1 : -1); // После перемещения каретки индексы обслуживаемых линий меняются местами.
				if(!didProcess[serviceIndex]) state = ArmState.RETIRE;
				
				if(state == ArmState.CUT || state == ArmState.EXTEND) {
					this.sawAngle += 45D;
				}

				if(actionDelay > 0) {
					actionDelay--;
					return;
				}

				switch(state) {
				// После позиционирования выдержать паузу и выдвинуть инструмент.
				case REPOSITION: {
					if(move()) {
						actionDelay = 2;
						state = ArmState.EXTEND;
						targetAngles[3] = saw ? -0.375D : -0.75D;
					}
				} break;
				case EXTEND:
					if(move()) {
						
						if(saw) {
							state = ArmState.CUT;
							targetAngles[2] = -targetAngles[2];
							cut = true;
						} else {
							state = ArmState.RETRACT;
							targetAngles[3] = 0D;
							strike = true;
						}
					}
					break;
				case CUT: {
					speed[2] = Math.abs(targetAngles[2] / 20D);
					if(move()) {
						state = ArmState.RETRACT;
						targetAngles[3] = 0D;
					}
				} break;
				case RETRACT:
					if(move()) {
						actionDelay = 2 + rand.nextInt(5);
						chooseNewArmPoistion();
						state = AssemblyFactoryAnimation.this.state == YuriState.RETIRING ? ArmState.RETIRE : ArmState.REPOSITION;
					}
					break;
				case RETIRE: {
					this.targetAngles[0] = 0;
					this.targetAngles[1] = 0;
					this.targetAngles[2] = 0;
					this.targetAngles[3] = 0;
					
					if(move()) {
						actionDelay = 2 + rand.nextInt(5);
						chooseNewArmPoistion();
						state = ArmState.WAIT;
					}
				} break;
				case WAIT: {
					if(AssemblyFactoryAnimation.this.state == YuriState.WORKING) this.state = ArmState.REPOSITION;
				} break;
				}
			}
			
			public void chooseNewArmPoistion() {
				
				double[][] pos = !saw ? new double[][] {
					// Боёк
					{10, 10, -10},
					{15, 15, -15},
					{25, 10, -15},
					{30, 0, -10},
					{-10, 10, 0},
					{-20, 30, -15}
				} : new double[][] {
					// Пила
					{-15, 15, -10},
					{-15, 15, -15},
					{-15, 15, 10},
					{-15, 15, 15},
					{-15, 15, 2},
					{-15, 15, -2}
				};
				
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
						interp(this.prevAngles[0], this.angles[0], interp),
						interp(this.prevAngles[1], this.angles[1], interp),
						interp(this.prevAngles[2], this.angles[2], interp),
						interp(this.prevAngles[3], this.angles[3], interp),
						interp(this.prevSawAngle, this.sawAngle, interp)
				};
			}
		}
    private static double interp(double a, double b, float t) { return a + (b-a)*t; }
	
	/*
     * Цикл: REPOSITION -> EXTEND -> CUT (для пилы) -> RETRACT.
     * При запланированном перемещении каретка переходит в RETIRING.
     * Манипуляторы после RETRACT возвращаются в исходное положение (RETIRE), затем WAIT.
     * После парковки обоих начинается SLIDING, затем снова WORKING.
     */
	
	public static enum YuriState {
		WORKING,
		RETIRING, // Ожидание парковки манипуляторов
		SLIDING // Перемещение каретки
	}

	public static enum ArmState {
		REPOSITION,
		EXTEND,
		CUT,
		RETRACT,
		RETIRE, // Возврат в исходное положение
		WAIT // Ожидание или перемещение каретки
	}

}
