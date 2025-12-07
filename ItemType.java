public enum ItemType {
    SALAD_CAPRESE(1500),
    SALAD_CAESAR(1800),
    PIZZA_MARGARITA(2000),
    PIZZA_PEPPERONI(2200),
    PASTA_BOLOGNESE(4000),
    PASTA_CARBONARA(3500),
    DESSERT_TIRAMISU(2500),
    DESSERT_CHEESECAKE(2000),
    COFFEE(1200),
    TEA(800),
    JUICE(1000),
    COCKTAIL(3000);
    private final long cookingTimeMs;

    ItemType(long cookingTimeMs) { this.cookingTimeMs = cookingTimeMs; }

    public long getCookingTimeMs() { return cookingTimeMs; }

    public boolean isDrink() {
        return this == COFFEE || this == TEA || this == JUICE || this == COCKTAIL;
    }
}