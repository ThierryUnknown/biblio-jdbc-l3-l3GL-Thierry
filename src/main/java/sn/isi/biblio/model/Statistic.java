package sn.isi.biblio.model;

public class Statistic {
    private String label;
    private int count;

    public Statistic(String label, int count) {
        this.label = label;
        this.count = count;
    }

    public String getLabel() { return label; }
    public int getCount() { return count; }

    @Override
    public String toString() { return label + " : " + count; }
}
