package com.gcq.loginpageuniverse;

import java.util.ArrayList;
import java.util.List;

public class NoticeDataHolder {
    private static NoticeDataHolder instance;
    private List<NoticeModel> bookmarkedList = new ArrayList<>();

    private NoticeDataHolder() {}

    public static NoticeDataHolder getInstance() {
        if (instance == null) {
            instance = new NoticeDataHolder();
        }
        return instance;
    }

    public void setBookmarkedList(List<NoticeModel> list) {
        this.bookmarkedList = list;
    }

    public List<NoticeModel> getBookmarkedList() {
        return bookmarkedList;
    }
}
