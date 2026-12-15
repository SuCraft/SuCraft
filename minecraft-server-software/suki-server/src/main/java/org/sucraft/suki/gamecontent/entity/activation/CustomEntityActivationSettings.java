package org.sucraft.suki.gamecontent.entity.activation;

import java.util.Random;

public final class CustomEntityActivationSettings {

    private CustomEntityActivationSettings() {
        throw new UnsupportedOperationException();
    }

    public static final class Immunity {

        private Immunity() {
            throw new UnsupportedOperationException();
        }

        public static final boolean SHEARED_SHEEP = true;
        public static final boolean NON_SITTING_PET_ANIMALS = true;

        public static final class Times {

            private Times() {
                throw new UnsupportedOperationException();
            }

            /*
            public static final int BABY = 5;
            */

            /*
            public static final int AXOLOTL_TARGETING_FISH = 20;
            public static final int AXOLOTL_TARGETING_SQUID = 20;
            public static final int CAT_TARGETING_RABBIT = 20;
            public static final int DEFAULT_MOB_TARGETING_MOB = 20;
            public static final int ENDERMAN_TARGETING_ENDERMITE = 20;
            public static final int FOX_TARGETING_CHICKEN = 20;
            public static final int GUARDIAN_TARGETING_SQUID = 20;
            public static final int LLAMA_TARGETING_WOLF = 20;
            public static final int MOB_TARGETING_TURTLE = 20;
            public static final int OCELOT_TARGETING_CHICKEN = 20;
            public static final int PIGLIN_TARGETING_HOGLIN = 20;
            public static final int PIGLIN_TARGETING_WITHER_SKELETON = 20;
            public static final int POLAR_BEAR_TARGETING_FOX = 20;
            public static final int SNOW_GOLEM_TARGETING_NON_PLAYER = 20;
            public static final int WITCH_TARGETING_WITCH = 20;
            public static final int WITHER_SKELETON_TARGETING_IRON_GOLEM = 20;
            public static final int WITHER_SKELETON_TARGETING_PIGLIN = 20;
            public static final int WITHER_SKELETON_TARGETING_SNOW_GOLEM = 20;
            public static final int WOLF_TARGETING_FOX = 20;
            public static final int WOLF_TARGETING_SHEEP = 20;
            public static final int ZOGLIN_TARGETING_NON_PLAYER = 20;
            */

        }

    }

    public static final class WakeUpDuration {

        private WakeUpDuration() {
            throw new UnsupportedOperationException();
        }

        /**
         * This value is sigma,
         * where the normal wake-up time will be multiplied by {@code normal(mu = 1, sigma)}.
         */
        public static final double STD_RATIO = 0.2;

        private static final Random random = new Random();

        public static int applyVariance(int duration) {
            return (int) Math.min(Integer.MAX_VALUE, Math.max(1, Math.round(duration * random.nextGaussian(1, STD_RATIO))));
        }

    }

}
