import java.util.Comparator;

class AnimalComparator implements Comparator<Animal> {
    public int compare(Animal a1, Animal a2)
    {
        if (a1.maxCycles == a2.maxCycles)
            return 0;
        else if (a1.maxCycles < a2.maxCycles)
            return 1;
        else
            return -1;
    }
}