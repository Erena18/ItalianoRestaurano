public class Constants {
    
    //Текстовые константы Restaurant
    public static final String START_WORK = "Начал работу.";
    public static final String END_WORK  = "Завершил работу.";
    public static final String CLOSE  = "Ресторан закрыт! Ciao-ciao!";

    //Текстовые константы CLient
    public static final String CLIENT_START  = "Гости начали приходить!";
    public static final String CLIENT_MADE_ORDER  = "Гости сделали заказ.";
    public static final String CLIENT_END  = "Все гости пришли.";

    //Текстовые константы Waiter
    public static final String WAITER  = "Официант";
    public static final String WAITER_START  = "Официант%d начал работу.";
    public static final String WAITER_ACCEPTED_ORDER  = "Официант%d принял заказ: %s";
    public static final String WAITING_DRINKS  = "Ожидаю напитки для заказа %d.";
    public static final String WAITING_DISHES  = "Ожидаю блюда для заказа %d.";
    public static final String WAITER_DELIVER = "Доставляю %s для заказа %d. Позиции: %s";
    public static final String WAITER_NO_DRINKS  = "В заказе %d нет напитков.";
    public static final String WAITER_NO_DISHES  = "В заказе %d нет блюд.";
    public static final String WAITER_NO_ITEMS  = "Заказ %d не содержит позиций.";
    public static final String WAITER_ORDER_DONE  = "Гость обслужен. Заказ %d.";
    public static final String WAITER_INTERRUPTED = "Работа официанта прервана.";
    public static final String READY_DRINKS  = "Напитки для заказа %d готовы.";
    public static final String READY_DISHES  = "Блюда для заказа %d готовы.";

    //Текстовые константы Cook
    public static final String COOK_START  = "Повар%d начал работу.";
    public static final String COOK_END  = "Повар%d завершил работу.";
    public static final String COOK_START_ITEM  = "Повар%d готовит блюдо: %s.";
    public static final String COOK_END_ITEM  = "Повар%d закончил готовить блюдо: %s.";
    public static final String COOK_NOT_FIND  = "Повар%d не нашел заказ.";
    public static final String COOK_INTERRUPTED  = "Работа повара%d прервана.";

    //Текстовые константы Bartender
    public static final String BARTENDER_START  = "Бармен%d начал работу.";
    public static final String BARTENDER_END  = "Бармен%d завершил работу.";
    public static final String BARTENDER_START_ITEM  = "Бармен%d готовит напиток: %s.";
    public static final String BARTENDER_END_ITEM  = "Бармен%d закончил готовить напиток: %s.";
    public static final String BARTENDER_NOT_FIND  = "Бармен не нашел заказ.";
    public static final String BARTENDER_INTERRUPTED  = "Работа бармена%d прервана.";

    public static final String ORDER  = "Заказ";
    public static final String POSITIONS  = "Позиции";
    public static final String DRINKS  = "напитки";
    public static final String DISHES  = "блюда";
    
    //Параметры симуляции
    public static final int NUMBER_WAITERS = 5;
    public static final int NUMBER_COOKS = 3;
    public static final int NUMBER_BARTENDERS = 2;
    public static final long SIMULATION_MS = 20_000;
}