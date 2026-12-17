package studio.model;

/** Актёр озвучивания. Ставка задаётся за одну реплику. */
public class Actor extends Person {
    private final String gender;
    private final String voiceAge;
    private final double rate;

    public Actor(int id, String fullName, String gender, String voiceAge, double rate, String contact) {
        super(id, fullName, contact);
        if (rate < 0) {
            throw new IllegalArgumentException("Ставка не может быть отрицательной");
        }
        this.gender = gender;
        this.voiceAge = voiceAge;
        this.rate = rate;
    }

    public String getGender() { return gender; }

    public String getVoiceAge() { return voiceAge; }

    public double getRate() { return rate; }

    @Override
    public String describe() {
        return "Актёр " + getFullName() + " (ставка " + rate + " за реплику)";
    }
}
