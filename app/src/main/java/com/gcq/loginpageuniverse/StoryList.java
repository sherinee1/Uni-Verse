package com.gcq.loginpageuniverse;

import android.os.Build;

import java.util.ArrayList;
import java.util.List;

public class StoryList {
    private final List<StoryModel> stories;

    public StoryList() {
        this.stories = new ArrayList<>();
    }

    public synchronized List<StoryModel> getStories() {
        return new ArrayList<>(stories);
    }

    public synchronized void setStories(List<StoryModel> newStories) {
        if (newStories != null) {
            stories.clear();
            stories.addAll(newStories);
        }
    }

    public synchronized void addStory(StoryModel story) {
        if (story != null) {
            stories.add(story);
        }
    }

    public synchronized void removeStory(String storyId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stories.removeIf(story -> story.getStoryId().equals(storyId));
        }
    }
}
