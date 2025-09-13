// 3. MONITOR DE BASE DE DATOS - Detecta cambios en tiempo real
package Coolbox.demo.observer;

import Coolbox.demo.conexion.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DatabaseChangeMonitor implements DashboardSubject {
    private static DatabaseChangeMonitor instance;
    private final List<DashboardObserver> observers = new ArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    // Cache de últimos valores conocidos
    private int lastAlertasCount = 0;
    private int lastReportesCount = 0;
    private int lastProductosCount = 0;
    
    // Estado de monitoreo
    private boolean isMonitoring = false;
    
    private DatabaseChangeMonitor() {}
    
    public static DatabaseChangeMonitor getInstance() {
        if (instance == null) {
            instance = new DatabaseChangeMonitor();
        }
        return instance;
    }
    
    @Override
    public void addObserver(DashboardObserver observer) {
        observers.add(observer);
        // Iniciar monitoreo cuando se agrega el primer observer
        if (!isMonitoring) {
            startMonitoring();
        }
    }
    
    @Override
    public void removeObserver(DashboardObserver observer) {
        observers.remove(observer);
        // Detener monitoreo si no hay observers
        if (observers.isEmpty() && isMonitoring) {
            stopMonitoring();
        }
    }
    
    @Override
    public void notifyObservers() {
        for (DashboardObserver observer : observers) {
            observer.onAlertasChanged();
            observer.onReportesChanged();
            observer.onProductosChanged();
        }
    }
    
    private void startMonitoring() {
        if (!isMonitoring) {
            isMonitoring = true;
            // Inicializar cache
            initializeCache();
            
            // Programar verificación cada 2 segundos
            scheduler.scheduleWithFixedDelay(this::checkForChanges, 2, 2, TimeUnit.SECONDS);
            System.out.println("🔍 Database Change Monitor iniciado");
        }
    }
    
    private void stopMonitoring() {
        if (isMonitoring) {
            isMonitoring = false;
            scheduler.shutdown();
            System.out.println("🛑 Database Change Monitor detenido");
        }
    }
    
    private void initializeCache() {
        try {
            lastAlertasCount = getCurrentAlertasCount();
            lastReportesCount = getCurrentReportesCount();
            lastProductosCount = getCurrentProductosCount();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void checkForChanges() {
        try {
            boolean hasChanges = false;
            
            // Verificar cambios en alertas
            int currentAlertasCount = getCurrentAlertasCount();
            if (currentAlertasCount != lastAlertasCount) {
                lastAlertasCount = currentAlertasCount;
                hasChanges = true;
                notifyAlertas();
            }
            
            // Verificar cambios en reportes
            int currentReportesCount = getCurrentReportesCount();
            if (currentReportesCount != lastReportesCount) {
                lastReportesCount = currentReportesCount;
                hasChanges = true;
                notifyReportes();
            }
            
            // Verificar cambios en productos
            int currentProductosCount = getCurrentProductosCount();
            if (currentProductosCount != lastProductosCount) {
                lastProductosCount = currentProductosCount;
                hasChanges = true;
                notifyProductos();
            }
            
            if (hasChanges) {
                System.out.println("✅ Cambios detectados - Notificando observers");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void notifyAlertas() {
        for (DashboardObserver observer : observers) {
            observer.onAlertasChanged();
        }
    }
    
    private void notifyReportes() {
        for (DashboardObserver observer : observers) {
            observer.onReportesChanged();
        }
    }
    
    private void notifyProductos() {
        for (DashboardObserver observer : observers) {
            observer.onProductosChanged();
        }
    }
    
    private int getCurrentAlertasCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM alertas";
        try (Connection con = DatabaseConnection.getInstance().createConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
    
    private int getCurrentReportesCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reportes";
        try (Connection con = DatabaseConnection.getInstance().createConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
    
    private int getCurrentProductosCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM productos";
        try (Connection con = DatabaseConnection.getInstance().createConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
    
    public void shutdown() {
        stopMonitoring();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
}