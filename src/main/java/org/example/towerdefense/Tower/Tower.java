package org.example.towerdefense.Tower;

import com.google.gson.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.example.towerdefense.Game;
import org.example.towerdefense.Model.TowerConfig;
import org.example.towerdefense.Model.TowerData;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Tower {
    private int damage = 5;
    private double range = 150.0;
    private double cooldown = 1.0;
    private int buildCost;
    private int upgradeCost = 25;
    private String aim = "erster";
    protected ImageView imageView;
    protected Game game;
    protected TowerShooter shooter;
    private Circle rangeCircle;
    private Color towerColor;
    private int id;
    private int damageCost = 50;
    private int speedCost = 75;
    private int rangeCost = 100;

    public Tower(Game game, Image image, Image projectileImage, Color color) {
        this.game = game;
        this.towerColor = color;

        imageView = new ImageView(image);
        imageView.setFitWidth(64);
        imageView.setFitHeight(64);
        imageView.setMouseTransparent(true);

        rangeCircle = new Circle(range);
        rangeCircle.setFill(towerColor);
        rangeCircle.setMouseTransparent(true);

        shooter = createShooter(damage, range, cooldown, projectileImage);
    }

    public static List<String> loadTowerOptions() {
        try (InputStream in = Tower.class.getResourceAsStream("/json/towers_conf.json")) {
            if (in == null) {
                throw new IllegalStateException("/json/towers_conf.json not found");
            }
            JsonArray towers = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonArray("towers");

            List<String> options = new ArrayList<>();
            for (JsonElement element : towers) {
                JsonObject tower = element.getAsJsonObject();
                int id = tower.get("id").getAsInt();
                int cost = tower.get("buildCost").getAsInt();
                options.add(towerOption("Tower" + (id + 1), cost));
            }
            return options;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String towerOption(String name, int cost) {
        return name + " (" + cost + ")";
    }


    /**
     * use after constructor so old code doesnt break
     *
     * @param id cur 0 - 3
     */
    public void overwriteToType(int id) {
        try (
                BufferedReader reader = new BufferedReader(
                        new FileReader("src/main/resources/json/towers_conf.json"))
        ) {
            TowerConfig conf = new Gson().fromJson(reader, TowerConfig.class);
            TowerData confData = conf.getTowersAsMap().get(id);

            if (confData == null) {
                System.out.println(this + " | no TowerConfig for id " + id);
                return;
            }

            this.id = id;
            this.aim = confData.getAim();
            this.range = confData.getRange();
            this.damage = confData.getDamage();
            this.cooldown = confData.getCooldown();
            this.buildCost = confData.getBuildCost();
            this.upgradeCost = confData.getUpgradeCost();

            // sync shooter and range circle with the config values
            shooter.setDamage(damage);
            shooter.setRange(range);
            shooter.setAttackCooldown(cooldown);
            rangeCircle.setRadius(range);

            System.out.println(this + " | configured with id " + id);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected TowerShooter createShooter(int damage, double range, double cooldown, Image projectileImage) {
        return new TowerShooter(game, imageView, damage, this, cooldown, range, 500, projectileImage);
}
    public void update(double dt) {
        shooter.update(dt); //

        rangeCircle.setCenterX(imageView.getLayoutX() + 32);
        rangeCircle.setCenterY(imageView.getLayoutY() + 32);
    }

    public ImageView getView() {
        return imageView;
    }

    public String setAim() {
        return aim;
    }

    public void getAim(String aim) {
        this.aim = aim;
    }

    public void upgradeDamage() {
        damage = damage + 10;
        shooter.setDamage(damage);
    }

    public void upgradeSpeed() {
        cooldown = cooldown / 1.2;
        shooter.setAttackCooldown(cooldown);
    }

    public void upgradeRange() {
        range = range + 25;

        shooter.setRange(range);
        rangeCircle.setRadius(range);
    }

    public int getBuildCost() {
        return buildCost;
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }

    public void addUpgradeCost(int upgradeCost) {
        upgradeCost = upgradeCost + 25;
        this.upgradeCost = upgradeCost;
    }

    public Circle getRangeCircle() {
        return rangeCircle;
    }

    public Color getDerivedColor() {
        return towerColor.deriveColor(0, 1.0, 1.0, 0.3);
    }

    public int getDamage() {
        return damage;
    }

    public double getCooldown() {
        return cooldown;
    }

    public int getId() {
        return id;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public double getRange() {
        return range;
    }

    public void setRange(double range) {
        this.range = range;
    }

    public void setCooldown(double cooldown) {
        this.cooldown = cooldown;
    }

    public int getDamageCost() {
        return damageCost;
    }

    public int getSpeedCost() {
        return speedCost;
    }

    public int getRangeCost() {
        return rangeCost;
    }

    public void raiseDamageCost() {
        damageCost += 50;
    }

    public void raiseSpeedCost() {
        speedCost += 75;
    }

    public void raiseRangeCost() {
        rangeCost += 100;
    }
}