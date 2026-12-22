package at.fhtw.quiznet.server;

/** Calculates points depending on how fast the player answered. */
class PointsCalculator {

    /** Half of the points are fixed, the other half gets smaller the longer the answer takes. */
    int calculate(int maxPoints, long usedMillis, long limitMillis) {
        long leftMillis = limitMillis - usedMillis;
        if (leftMillis < 0) {
            leftMillis = 0;
        }
        int fixedPoints = maxPoints / 2;
        long bonus = (maxPoints - fixedPoints) * leftMillis / limitMillis;
        return fixedPoints + (int) bonus;
    }
}
