package Coolbox.demo.utilidades;

import Coolbox.demo.admintemas.PanelThemes;
import com.formdev.flatlaf.*;
import com.formdev.flatlaf.util.LoggingFacade;

import javax.swing.*;
import java.util.*;
import java.util.prefs.Preferences;

public class DemoPreferences {

    // PRINCIPIO SRP (Single Responsibility):
    // La clase solo se encarga de manejar preferencias de usuario persistidas.
    // Incluye look-and-feel y búsquedas recientes.

    public static final String PREFERENCES_ROOT_PATH = ".";
    public static final String KEY_LAF = "laf";
    public static final String KEY_LAF_THEME = "lafTheme";
    public static final String KEY_RECENT_SEARCH = "recentSearch";
    public static final String KEY_RECENT_SEARCH_FAVORITE = "recentSearchFavorite";

    public static final String RESOURCE_PREFIX = "res:";
    public static final String THEME_UI_KEY = "flatlaf.demo.theme";

    private static Preferences state;

    // DIP (Dependency Inversion Principle - NO CUMPLIDO):
    // Estamos acoplados directamente a java.util.prefs.Preferences (clase concreta).
    // Ideal: trabajar con una interfaz o abstracción de almacenamiento.
    public static Preferences getState() {
        return state;
    }

    public static void init() {
        // SRP: Inicializa las preferencias en un nodo fijo
        state = Preferences.userRoot().node(PREFERENCES_ROOT_PATH);
    }

    public static void setupLaf() {
        // SRP: Configura el Look & Feel usando preferencias guardadas
        try {
            String lafClassName = state.get(KEY_LAF, FlatLightLaf.class.getName());
            if (IntelliJTheme.ThemeLaf.class.getName().equals(lafClassName)) {
                String theme = state.get(KEY_LAF_THEME, "");
                if (theme.startsWith(RESOURCE_PREFIX)) {
                    IntelliJTheme.setup(PanelThemes.class.getResourceAsStream(
                            PanelThemes.THEMES_PACKAGE + theme.substring(RESOURCE_PREFIX.length())));
                } else {
                    FlatLightLaf.setup();
                }
                if (!theme.isEmpty()) {
                    UIManager.getLookAndFeelDefaults().put(THEME_UI_KEY, theme);
                }
            } else {
                UIManager.setLookAndFeel(lafClassName);
            }
        } catch (Exception e) {
            // Manejo robusto de errores
            LoggingFacade.INSTANCE.logSevere(null, e);
            FlatLightLaf.setup();
        }

        // Escucha cambios de Look & Feel para persistirlos automáticamente
        UIManager.addPropertyChangeListener(e -> {
            if (e.getPropertyName().equals("lookAndFeel")) {
                state.put(KEY_LAF, UIManager.getLookAndFeel().getClass().getName());
            }
        });
    }

    public static String[] getRecentSearch(boolean favorite) {
        // SRP: Obtener lista de búsquedas recientes o favoritas
        String stringArr = state.get(favorite ? KEY_RECENT_SEARCH_FAVORITE : KEY_RECENT_SEARCH, null);
        if (stringArr == null || stringArr.trim().isEmpty()) return null;
        return stringArr.trim().split(",");
    }

    public static void addRecentSearch(String value, boolean favorite) {
        // SRP: Añadir búsqueda a lista de recientes o favoritas
        String[] oldRecent = getRecentSearch(false);
        String[] oldFavorite = getRecentSearch(true);

        if (favorite) {
            if (oldRecent != null) {
                // Remover de recientes si se agrega a favoritas
                List<String> list = new ArrayList<>(Arrays.asList(oldRecent));
                list.remove(value);
                state.put(KEY_RECENT_SEARCH, String.join(",", list));
            }
            if (oldFavorite != null) {
                List<String> list = new ArrayList<>(Arrays.asList(oldFavorite));
                list.remove(value);
                list.add(0, value);
                state.put(KEY_RECENT_SEARCH_FAVORITE, String.join(",", list));
            } else {
                state.put(KEY_RECENT_SEARCH_FAVORITE, value);
            }
        } else {
            if (oldFavorite != null) {
                List<String> list = new ArrayList<>(Arrays.asList(oldFavorite));
                if (list.contains(value)) {
                    return;
                }
            }
            if (oldRecent == null) {
                state.put(KEY_RECENT_SEARCH, value);
            } else {
                List<String> list = new ArrayList<>(Arrays.asList(oldRecent));
                list.remove(value);
                list.add(0, value);
                state.put(KEY_RECENT_SEARCH, String.join(",", list));
            }
        }
    }

    public static void removeRecentSearch(String value, boolean favorite) {
        // SRP: Remover valor de la lista de recientes o favoritas
        String[] oldRecent = getRecentSearch(favorite);
        if (oldRecent != null) {
            List<String> list = new ArrayList<>(Arrays.asList(oldRecent));
            list.remove(value);
            state.put(favorite ? KEY_RECENT_SEARCH_FAVORITE : KEY_RECENT_SEARCH, String.join(",", list));
        }
    }
}
