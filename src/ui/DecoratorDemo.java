package ui;

import model.Asset;
import model.MediaState;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

public class DecoratorDemo {
    public static void main(String[] args) {
        Asset photo = new Asset("A1", "P1", Asset.AssetType.IMAGE,
                "banner.png", "assets/banner.png", "", "");

        MediaProcessor original = new BaseMediaProcessor(MediaState.from(photo));
        MediaProcessor edited = new GrayscaleDecorator(
                new RotateDecorator(new CropDecorator(original, 800, 600), 90));

        System.out.println("Before: " + original.process());
        System.out.println("After : " + edited.process());
    }
}