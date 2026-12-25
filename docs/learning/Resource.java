public class Resource {

   private String name;
   private String type;

   public Resource(String name, String type) {
    this.name = name;
    this.type = type;
}

    public String describe() {
        return name + " is a " + type;
    }

    public static void main(String[] args) {
    Resource room = new Resource("Room A", "room");
    System.out.println(room.describe());
    }
}