package model;

import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;

public interface Edit {
    MediaProcessor wrap(MediaProcessor processor);

    record Crop(int width, int height) implements Edit {
        public MediaProcessor wrap(MediaProcessor p) {
            return new CropDecorator(p, width, height);
        }
    }

    record Rotate(int degrees) implements Edit {
        public MediaProcessor wrap(MediaProcessor p) {
            return new RotateDecorator(p, degrees);
        }
    }

    record Volume(int level) implements Edit {
        public MediaProcessor wrap(MediaProcessor p) {
            return new VolumeDecorator(p, level);
        }
    }

    record TextOverlay(String text) implements Edit {
        public MediaProcessor wrap(MediaProcessor p) {
            return new TextOverlayDecorator(p, text);
        }
    }

    record Grayscale() implements Edit {
        public MediaProcessor wrap(MediaProcessor p) {
            return new GrayscaleDecorator(p);
        }
    }
}