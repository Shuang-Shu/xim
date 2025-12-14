package module.grid;
public interface GridInterfaces {
    interface Readable {
        boolean isValid(int x, int y);
        int getValue(int x, int y);
    }
    interface Writable extends Readable {
        void scheduleModification(int x, int y, int delta);
    }
}
