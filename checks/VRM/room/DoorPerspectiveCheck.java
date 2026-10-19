package VRM.room;

import java.awt.image.BufferedImage;
import VRM.room.RoomEnums.DoorDirection;

/** javac -cp bin:. -d /tmp checks/VRM/room/DoorPerspectiveCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. VRM.room.DoorPerspectiveCheck
 */
public final class DoorPerspectiveCheck {
    public static void main(String[] args) {
        DoorSprites sprites = new DoorSprites();
        int cases = 0;
        for (DoorDirection direction : DoorDirection.values()) {
            for (boolean boss : new boolean[]{false, true}) {
                for (boolean open : new boolean[]{false, true}) {
                    BufferedImage reference = sprites.get(1, direction, boss, open);
                    if (reference.getWidth() != 96 || reference.getHeight() != 96) {
                        throw new AssertionError("First-floor door uses a different projection");
                    }
                    for (int floor = 2; floor <= 3; floor++) {
                        BufferedImage image = sprites.get(floor, direction, boss, open);
                        if (image.getWidth() != reference.getWidth() || image.getHeight() != reference.getHeight()) {
                            throw new AssertionError("Different door proportions: floor " + floor);
                        }
                        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
                            if ((image.getRGB(x, y) >>> 24) != (reference.getRGB(x, y) >>> 24)) {
                                throw new AssertionError("Different projected frame footprint: floor " + floor + ", " + direction);
                            }
                        }
                        cases++;
                    }
                }
            }
        }
        System.out.println("PASS: " + cases + " confronti fra piani, medesima proiezione e sagoma delle porte normali/boss, aperte/chiuse, nelle quattro direzioni.");
    }
}
