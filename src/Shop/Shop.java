package Shop;

import Data.User;
import Data.Cabinet.PA;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;

import static Ui.Main.*;
import static Util.Util.*;

/**
 * Контур магазина: управляет вкладкой «Магазин», создаёт личный кабинет (PA) и запускает главное меню.
 */
public class Shop {
    // Прочее
    /** Личный кабинет пользователя (инициализируется при входе в аккаунт). */
    private PA pa;

    // ТабПанель
    /** Главная панель вкладок магазина. Хранится статически для доступа из других классов. */
    public static TabPane tabPane = new TabPane();

    // Вкладки
    /** Вкладка «Магазин» с основным содержимым интерфейса покупок. */
    private Tab shopTab = new Tab("Магазин");


    public PA getPa() {
        return pa;
    }
    public void setPa(PA pa) {
        this.pa = pa;
    }
    public Tab getShopTab() {
        return shopTab;
    }
    public void setShopTab(Tab shopTab) {
        this.shopTab = shopTab;
    }

    /**
     * Инициализирует UI магазина: очищает корень, добавляет {@link #tabPane}, создаёт PA и открывает главное меню.
     *
     * @param root корневой контейнер сцены
     * @param user текущий пользователь
     */
    public void shop(VBox root, User user) {
        try {
            root.getChildren().clear();

            out("Shop/Shop.java: Вошли в shop");

            root.getChildren().add(tabPane);
            if (!tabPane.getTabs().contains(getShopTab())) {
                tabPane.getTabs().setAll(getShopTab());
            }

            createPA(user);
            getPa().mainMenu();
        }
        catch (Exception e) {
            out("Shop/Shop.java: Ошибка в shop: " + e.getMessage());
            try {
                errMess(root, "Ошибка открытия магазина: " + e.getMessage());
            }
            catch (Exception ignored) {
                out("Shop/Shop.java: Непредвиденная ошибка в методе shop: " + ignored.getMessage());
            }
        }
    }

    /**
     * Создаёт/подцепляет личный кабинет {@link PA} для пользователя и загружает его карты.
     * <p>
     * Логика поиска: пытается найти пользователя с тем же userID в кеше ({@code getList()}).
     * Если не найден — продолжает с переданным объектом, затем инициализирует PA.
     *
     * @param user пользователь, для которого создаётся PA
     * @throws IllegalArgumentException если {@code user == null}
     */
    public void createPA(User user) {
        try {
            if (user == null) {
                out("Shop/Shop.java: " + user + " → некорректный вызов.");
                throw new IllegalArgumentException("Shop.createPA: user is null");
            }
            else {
                out("Shop/Shop.java: Вызов корректный, пользователь : №" + user.getUserID());
            }

            // ищем по indexValid/userID
            User fromStore = null;
            for (User u : getList()) {
                if (u.getUserID() == user.getUserID()) {
                    fromStore = u;
                    break;
                }
            }

            if (fromStore == null) {
                out("Shop/Shop.java: в файле не найден пользователь с indexValid=" + user.getUserID() + ", используем переданный объект.");
                fromStore = user;
            }

            for (User u : getList()) {
                if (u.getUserID() == user.getUserID()) {
                    setPa(new PA(u));
                    u.setPa(getPa());
                    u.loadCards(u);
                    getPa().setCard(u.getCard());
                    getPa().setTittle();
                    return;
                }
            }
            out("Shop/Shop.java: Создали ЛК");
        }
        catch (Exception e) {
            out("Shop/Shop.java: Ошибка в createPA: " + e.getMessage());
            throw e; // сохраняем исходное поведение
        }
    }
}