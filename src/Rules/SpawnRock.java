package Rules;

public record SpawnRock(String kind) implements Action {
    public SpawnRock {
        if (!kind.equals("falling") && !kind.equals("exploding")) {
            throw new IllegalArgumentException("kind must be falling or exploding");
        }
    }

    @Override
    public void execute(GameContext ctx) {
        ctx.spawnRock(kind.equals("falling") ? "FallingRock" : "ExplodingRock");
    }

    @Override
    public String describe() {
        return "spawn a " + kind + " rock";
    }
}