package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/25/23
 * Time: 2:17 PM
 */
import org.apache.jmeter.testelement.AbstractTestElement;

public class MessageField extends AbstractTestElement {
    static final String CONTENT = "content";
    static final String TAG = "tag";

    public MessageField() {
    }

    MessageField(String name, String content) {
        this(name, content, "");
    }

    MessageField(String name, String content, String tag) {
        this.setName(name);
        this.setTag(tag);
        this.setContent(content);
    }

    public String getContent() {
        return this.getPropertyAsString("content");
    }

    public void setContent(String content) {
        this.setProperty("content", content);
    }

    public String getTag() {
        return this.getPropertyAsString("tag");
    }

    public void setTag(String tag) {
        this.setProperty("tag", tag);
    }

    public String toString() {
        return this.getTag().isEmpty() ? "DE" + this.getName() + "=" + this.getContent() : "DE" + this.getName() + "=" + this.getTag() + ":" + this.getContent();
    }
}
