import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WeatherForecastApp extends JFrame {
    private static final String API_KEY = "42cdaf0c3e43f1348b1616d6da2dfe76";
    private static final String WEATHER_API_URL = "https://api.openweathermap.org/data/2.5/weather";
    
    // UI Components
    private JLabel locationLabel;
    private JLabel temperatureLabel;
    private JLabel descriptionLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel pressureLabel;
    private JLabel feelsLikeLabel;
    private JTextField searchField;
    private JButton searchButton;
    private JButton locationButton;
    private JLabel weatherIconLabel;
    
    // Colors for modern UI
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color TEXT_COLOR = new Color(44, 62, 80);
    private final Color ACCENT_COLOR = new Color(231, 76, 60);

    public WeatherForecastApp() {
        initializeGUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Weather Forecast Application");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Load default weather
        loadWeatherData("New Delhi");
    }

    private void initializeGUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Create header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Create main content panel
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Weather Forecast", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.setBackground(PRIMARY_COLOR);

        searchField = new JTextField(15);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        searchButton = createStyledButton("Search", PRIMARY_COLOR);
        locationButton = createStyledButton("Delhi Weather", ACCENT_COLOR);

        searchPanel.add(new JLabel("City: "));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(locationButton);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.SOUTH);

        // Add action listeners
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchWeather();
            }
        });
        
        locationButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadWeatherData("New Delhi");
            }
        });
        
        searchField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchWeather();
            }
        });

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Current weather panel
        JPanel currentWeatherPanel = createCurrentWeatherPanel();
        mainPanel.add(currentWeatherPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createCurrentWeatherPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Location
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        locationLabel = createStyledLabel("Select a location", 20, Font.BOLD);
        locationLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(locationLabel, gbc);

        // Temperature and Icon
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        temperatureLabel = createStyledLabel("--°C", 48, Font.BOLD);
        temperatureLabel.setForeground(PRIMARY_COLOR);
        panel.add(temperatureLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        weatherIconLabel = new JLabel("🌤️");
        weatherIconLabel.setFont(new Font("Arial Unicode MS", Font.PLAIN, 48));
        weatherIconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(weatherIconLabel, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        descriptionLabel = createStyledLabel("--", 16, Font.PLAIN);
        descriptionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(descriptionLabel, gbc);

        // Weather details
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 3;
        feelsLikeLabel = createInfoLabel("Feels like: --°C");
        panel.add(feelsLikeLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        humidityLabel = createInfoLabel("Humidity: --%");
        panel.add(humidityLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        windLabel = createInfoLabel("Wind: -- km/h");
        panel.add(windLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        pressureLabel = createInfoLabel("Pressure: -- hPa");
        panel.add(pressureLabel, gbc);

        return panel;
    }

    private JLabel createStyledLabel(String text, int fontSize, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", style, fontSize));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = createStyledLabel(text, 14, Font.PLAIN);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        label.setBackground(new Color(248, 249, 250));
        label.setOpaque(true);
        return label;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void searchWeather() {
        String location = searchField.getText().trim();
        if (location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a city name", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        searchButton.setEnabled(false);
        searchButton.setText("Searching...");
        
        // Run in background thread
        new Thread(new Runnable() {
            public void run() {
                try {
                    loadWeatherData(location);
                } finally {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            searchButton.setEnabled(true);
                            searchButton.setText("Search");
                        }
                    });
                }
            }
        }).start();
    }

    private void loadWeatherData(String location) {
        try {
            String weatherUrl = WEATHER_API_URL + "?q=" + location.replace(" ", "%20") + "&appid=" + API_KEY + "&units=metric";
            String response = makeHttpRequest(weatherUrl);
            
            if (response != null && !response.isEmpty()) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        parseAndUpdateWeather(response);
                    }
                });
            }
        } catch (Exception e) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(WeatherForecastApp.this, 
                        "Error fetching weather data: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
    }

    private String makeHttpRequest(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "WeatherApp/1.0");

            int responseCode = connection.getResponseCode();
            
            BufferedReader reader;
            if (responseCode == 200) {
                reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            } else {
                reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
            }
            
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            if (responseCode == 200) {
                return response.toString();
            } else {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        JOptionPane.showMessageDialog(WeatherForecastApp.this, 
                            "City not found or API error (Code: " + responseCode + ")", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                return null;
            }
        } catch (Exception e) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    JOptionPane.showMessageDialog(WeatherForecastApp.this, 
                        "Network error: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            return null;
        }
    }

    private void parseAndUpdateWeather(String jsonResponse) {
        try {
            // Simple JSON parsing using regex (basic but reliable)
            String cityName = extractJsonValue(jsonResponse, "name");
            String country = extractNestedJsonValue(jsonResponse, "sys", "country");
            locationLabel.setText(cityName + ", " + country);

            // Temperature data
            String tempStr = extractNestedJsonValue(jsonResponse, "main", "temp");
            String feelsLikeStr = extractNestedJsonValue(jsonResponse, "main", "feels_like");
            String humidityStr = extractNestedJsonValue(jsonResponse, "main", "humidity");
            String pressureStr = extractNestedJsonValue(jsonResponse, "main", "pressure");

            if (!tempStr.isEmpty()) {
                int temp = (int) Math.round(Double.parseDouble(tempStr));
                temperatureLabel.setText(temp + "°C");
            }

            if (!feelsLikeStr.isEmpty()) {
                int feelsLike = (int) Math.round(Double.parseDouble(feelsLikeStr));
                feelsLikeLabel.setText("Feels like: " + feelsLike + "°C");
            }

            if (!humidityStr.isEmpty()) {
                humidityLabel.setText("Humidity: " + humidityStr + "%");
            }

            if (!pressureStr.isEmpty()) {
                pressureLabel.setText("Pressure: " + pressureStr + " hPa");
            }

            // Weather description
            String description = extractArrayValue(jsonResponse, "weather", "description", 0);
            if (!description.isEmpty()) {
                descriptionLabel.setText(capitalizeWords(description));
            }

            // Wind data
            String windSpeedStr = extractNestedJsonValue(jsonResponse, "wind", "speed");
            if (!windSpeedStr.isEmpty()) {
                double windSpeed = Double.parseDouble(windSpeedStr) * 3.6; // Convert m/s to km/h
                windLabel.setText("Wind: " + Math.round(windSpeed) + " km/h");
            }

            // Weather icon
            String icon = extractArrayValue(jsonResponse, "weather", "icon", 0);
            if (!icon.isEmpty()) {
                weatherIconLabel.setText(getWeatherEmoji(icon));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error parsing weather data: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Simple JSON value extraction using regex
    private String extractJsonValue(String json, String key) {
        try {
            Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
            Matcher matcher = pattern.matcher(json);
            if (matcher.find()) {
                return matcher.group(1);
            }
            
            // Try for number values
            pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*([^,}]+)");
            matcher = pattern.matcher(json);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        } catch (Exception e) {
            // Ignore
        }
        return "";
    }

    private String extractNestedJsonValue(String json, String parentKey, String childKey) {
        try {
            Pattern parentPattern = Pattern.compile("\"" + parentKey + "\"\\s*:\\s*\\{([^}]+)\\}");
            Matcher parentMatcher = parentPattern.matcher(json);
            if (parentMatcher.find()) {
                String parentContent = parentMatcher.group(1);
                return extractJsonValue("{" + parentContent + "}", childKey);
            }
        } catch (Exception e) {
            // Ignore
        }
        return "";
    }

    private String extractArrayValue(String json, String arrayKey, String valueKey, int index) {
        try {
            Pattern arrayPattern = Pattern.compile("\"" + arrayKey + "\"\\s*:\\s*\\[([^\\]]+)\\]");
            Matcher arrayMatcher = arrayPattern.matcher(json);
            if (arrayMatcher.find()) {
                String arrayContent = arrayMatcher.group(1);
                // For simplicity, just get the first object in array
                Pattern objectPattern = Pattern.compile("\\{([^}]+)\\}");
                Matcher objectMatcher = objectPattern.matcher(arrayContent);
                if (objectMatcher.find()) {
                    String objectContent = objectMatcher.group(1);
                    return extractJsonValue("{" + objectContent + "}", valueKey);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return "";
    }

    private String capitalizeWords(String str) {
        if (str == null || str.isEmpty()) return str;
        
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
            }
        }
        return result.toString().trim();
    }

    private String getWeatherEmoji(String icon) {
        if (icon.length() < 2) return "🌤️";
        
        String iconCode = icon.substring(0, 2);
        switch (iconCode) {
            case "01": return "☀️";
            case "02": return "⛅";
            case "03": case "04": return "☁️";
            case "09": case "10": return "🌧️";
            case "11": return "⛈️";
            case "13": return "❄️";
            case "50": return "🌫️";
            default: return "🌤️";
        }
    }

    public static void main(String[] args) {
        // Set system look and feel
       
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new WeatherForecastApp().setVisible(true);
            }
        });
    }
}