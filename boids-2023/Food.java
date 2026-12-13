public class Food {
    public int xPos;
    public int yPos;
    public int size;
    public boolean eaten = false;

    public Food(int xRange, int yRange) {
        this.xPos = 10 +(int)(xRange * Math.random());
        this.yPos = 10 + (int)(yRange * Math.random());
        this.size = (int)(5 + Math.random() * 10);
    }

    public Food(int x, int y, int size) {
        this.xPos = x;
        this.yPos = y;
        this.size = size;

    }

    public int getEnergy(){
        return size * 5;
    }


    public Food copyOf() {
        return new Food(xPos, yPos, size);
    }

   
    public boolean equals(Food f) {
        return this.xPos == f.xPos && this.yPos == f.yPos && this.size == f.size;
    }
}
