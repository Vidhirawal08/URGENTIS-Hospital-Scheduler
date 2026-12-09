package utils;

import java.util.List;

public class HospitalRecord<T> {

    private final T record;

    public HospitalRecord(T record) {
        this.record = record;
    }

    public T getRecord() {
        return record;
    }

    public void display() {
        System.out.println(record);
    }

    public <E> void displayGeneric(E item) {
        System.out.println(item);
    }

    public <E extends Number> void displayBounded(E item) {
        System.out.println(item);
    }

    public static void displayRecords(
            List<? extends HospitalRecord<?>> records) {
        for (HospitalRecord<?> hospitalRecord : records) {
            hospitalRecord.display();
        }
    }
}
