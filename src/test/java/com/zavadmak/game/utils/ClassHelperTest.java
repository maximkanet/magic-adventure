package com.zavadmak.game.utils;

import com.zavadmak.game.domain.GuineaPig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class ClassHelperTest {

    @Test
    public void prepare_isPrepared_true() {
        ClassHelper helper = new ClassHelper("com.zavadmak.game.domain.GuineaPig");

        helper.prepare();

        Assertions.assertTrue(helper.isPrepared());
    }

    @ParameterizedTest
    @CsvSource({
            "@game.domain.GuineaPig, @game, com.zavadmak.game",
            "@game.domain.Bobcat, @game, com.zavadmak.game"})
    public void replacePrefix_ReplacePrefix_classIsPrepared(String className, String prefix, String replaceTo) {
        ClassHelper helper = new ClassHelper(className);
        helper.replacePrefix(prefix, replaceTo);
        helper.prepare();
        Assertions.assertTrue(helper.isPrepared());
    }

    @ParameterizedTest
    @CsvSource({
            "@game.domain.NotExistsClass, @game, com.zavadmak.game",
            "@game.domain.UnknownClass, @game, com.zavadmak.game"})
    public void replacePrefix_ReplacePrefix_classIsNotPrepared(String className, String prefix, String replaceTo) {
        ClassHelper helper = new ClassHelper(className);
        helper.replacePrefix(prefix, replaceTo);
        helper.prepare();
        Assertions.assertFalse(helper.isPrepared());
    }

    @ParameterizedTest
    @CsvSource({
            "com.zavadmak.game.domain.GuineaPig, move, false",
            "com.zavadmak.game.domain.GuineaPig, sound, true",
    })
    public void hasPublicMethod_HasPublicMethodMove_false(String className, String methodName, boolean isPublic) {
        ClassHelper helper = new ClassHelper(className);
        helper.prepare();
        if (!helper.isPrepared()) {
            Assertions.fail("Class is not found");
        }
        Assertions.assertEquals(helper.hasPublicMethod(methodName), isPublic);
    }

    @Test
    public void newInstance_createNewBobcatInstance() {
        ClassHelper helper = new ClassHelper("com.zavadmak.game.domain.Bobcat");
        helper.prepare();
        if (!helper.isPrepared()) {
            Assertions.fail("Class is not found");
        }
        Object o = helper.newInstance("The bobcat");
        Assertions.assertNotNull(o);
    }

    @Test
    public void callMethod_CallSoundMethod_Oink() {
        ClassHelper helper = new ClassHelper("com.zavadmak.game.domain.GuineaPig");
        helper.prepare();
        if (!helper.isPrepared()) {
            Assertions.fail("Class is not found");
        }
        if (!helper.hasPublicMethod("sound")) {
            Assertions.fail("The sound method is not public or not exists");
        }
        Object o = helper.newInstance();
        if (o == null) {
            Assertions.fail("Instance is not created");
        }
        Object r = helper.callMethod(o, "sound");
        Assertions.assertEquals(r, "Oink");
    }
}
