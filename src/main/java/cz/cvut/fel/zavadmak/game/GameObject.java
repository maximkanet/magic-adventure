package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.graphics.Material;
import cz.cvut.fel.zavadmak.game.utils.Transform;
import cz.cvut.fel.zavadmak.game.utils.Vector;

public class GameObject {
    protected final Transform transform;
    protected Material material;

    public GameObject() {
        transform = new Transform();
    }
    public Transform getTransform() {
        return this.transform;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }
}
