package de.darkplugins.relevantCommandsOnly.Utils;

import org.bukkit.ChatColor;

import java.awt.Color;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorFormat {

    public static String translateColor(String text) {
        // Format the tags
        text = reworkTags(text);
        // Translating normal ColorCodes
        text = ChatColor.translateAlternateColorCodes('&', text);
        // Pattern to match gradient tags
        Pattern gradientPattern = Pattern.compile("<gradient:#([a-fA-F0-9]{6}):#([a-fA-F0-9]{6})>(.*?)</gradient>");
        Matcher gradientMatcher = gradientPattern.matcher(text);
        while (gradientMatcher.find()) {
            String fullMatch = gradientMatcher.group(0);
            String startColorCode = gradientMatcher.group(1);
            String endColorCode = gradientMatcher.group(2);
            String gradientText = gradientMatcher.group(3);
            Color startColor = Color.decode("#" + startColorCode);
            Color endColor = Color.decode("#" + endColorCode);
            String gradientResult = createGradientText(gradientText, startColor, endColor);
            text = text.replace(fullMatch, gradientResult);
        }

        // Pattern to match single color tags
        Pattern colorPattern = Pattern.compile("<#([a-fA-F0-9]{6})>(.*?)</#>");
        Matcher colorMatcher = colorPattern.matcher(text);
        while (colorMatcher.find()) {
            String fullMatch = colorMatcher.group(0);
            String colorCode = colorMatcher.group(1);
            String colorText = colorMatcher.group(2);
            net.md_5.bungee.api.ChatColor color = net.md_5.bungee.api.ChatColor.of(Color.decode("#" + colorCode));
            String colorResult = color + colorText;
            text = text.replace(fullMatch, colorResult);
        }

        return text;
    }

    private static String createGradientText(String text, Color startColor, Color endColor) {
        StringBuilder gradientText = new StringBuilder();
        int length = text.length();

        // Calculate the color step increments
        double redStep = (endColor.getRed() - startColor.getRed()) / (double) length;
        double greenStep = (endColor.getGreen() - startColor.getGreen()) / (double) length;
        double blueStep = (endColor.getBlue() - startColor.getBlue()) / (double) length;

        for (int i = 0; i < length; i++) {
            // Calculate the color for the current character
            int red = (int) (startColor.getRed() + redStep * i);
            int green = (int) (startColor.getGreen() + greenStep * i);
            int blue = (int) (startColor.getBlue() + blueStep * i);

            net.md_5.bungee.api.ChatColor color = net.md_5.bungee.api.ChatColor.of(new Color(red, green, blue));
            gradientText.append(color).append(text.charAt(i));
        }

        return gradientText.toString();
    }

    private static String reworkTags(String text) {
        StringBuilder result = new StringBuilder();
        Stack<String> tagStack = new Stack<>();
        Pattern pattern = Pattern.compile("(<(gradient:#([a-fA-F0-9]{6}):#([a-fA-F0-9]{6})|#([a-fA-F0-9]{6}))>)|(&[0-9a-fk-or])|</(gradient|#)>");
        Matcher matcher = pattern.matcher(text);
        int lastPos = 0;

        while (matcher.find()) {
            result.append(text, lastPos, matcher.start());
            String matchedGroup = matcher.group();

            if (matchedGroup.startsWith("&")) {
                // Close all open tags before a color code
                while (!tagStack.isEmpty()) {
                    result.append("</").append(tagStack.pop()).append(">");
                }
                result.append(matchedGroup);
            } else if (matchedGroup.startsWith("</")) {
                // Remove the corresponding opening tag from the stack if the closing tag is already present
                String closeTag = matcher.group(7);
                if (!tagStack.isEmpty() && tagStack.peek().equals(closeTag)) {
                    tagStack.pop();
                }
                result.append(matchedGroup);
            } else {
                // Close any open tags before starting a new one
                if (!tagStack.isEmpty()) {
                    result.append("</").append(tagStack.peek()).append(">");
                }
                String tag = matcher.group(2);
                if (tag.startsWith("gradient")) {
                    tagStack.push("gradient");
                } else {
                    tagStack.push("#");
                }
                result.append(matchedGroup);
            }

            lastPos = matcher.end();
        }

        result.append(text.substring(lastPos));

        // Close any remaining open tags
        while (!tagStack.isEmpty()) {
            result.append("</").append(tagStack.pop()).append(">");
        }

        return result.toString();
    }
}