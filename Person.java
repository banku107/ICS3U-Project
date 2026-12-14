public class Person {

    public static final int MAX_CLEANLINESS = 10;

    private String name;
    private int cleanliness;
    private int age;

    public Person(String name, int cleanliness, int age) {
        this.name = name;
        setCleanliness(cleanliness);
        this.age = age;

    }

    // used when stats get filled in later, like in customer. chains to big constructor
    public Person() {
        this("Nobody", MAX_CLEANLINESS / 2, 0);
    }

    public String getName() {
        return name;
    }

    public int getCleanliness() {
        return cleanliness;
    }

    public int getAge() {

        return age;
    }

    public void setName(String name) {
        this.name = name;
    }

    // cleanliness can only be 0-10, set it in bounds

    public void setCleanliness(int cleanliness) {
        if (cleanliness < 0) {
            cleanliness = 0;
        }
        if (cleanliness > MAX_CLEANLINESS) {
            cleanliness = MAX_CLEANLINESS;
        }
        this.cleanliness = cleanliness;
    }

    public void setAge(int age) {

        this.age = age;
    }

    @Override
    public String toString() {
        return name + ", age " + age + ", cleanliness " + cleanliness + "/" + MAX_CLEANLINESS;
    }
}
