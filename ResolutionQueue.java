package com.unionarena.sandbox;

import java.util.*;
import java.util.function.Consumer;

/** Resolves abilities after the current instruction, including abilities created during resolution. */
public final class ResolutionQueue {
    public interface Ability { void resolve(Runnable complete); }
    public interface Order { void choose(int owner,List<Task> choices,Consumer<Task> selected); }
    public static final class Task {
        public final int owner;
        public final String label;
        final Ability ability;
        Task(int owner,String label,Ability ability){this.owner=owner;this.label=label;this.ability=ability;}
    }
    private final List<Task> pending=new ArrayList<>();
    private boolean draining;
    public void add(int owner,String label,Ability ability) {
        if(owner<0 || owner>1)throw new IllegalArgumentException("owner");
        pending.add(new Task(owner,label,ability));
    }
    public boolean busy(){return draining || !pending.isEmpty();}
    public int size(){return pending.size();}
    public void drain(int active,Order order,Runnable finished) {
        if(draining)throw new IllegalStateException("Resolution already in progress");
        draining=true;step(active,order,finished);
    }
    private void step(int active,Order order,Runnable finished) {
        if(pending.isEmpty()){draining=false;finished.run();return;}
        int owner=pending.stream().anyMatch(t->t.owner==active)?active:1-active;
        List<Task> choices=new ArrayList<>();
        for(Task t:pending)if(t.owner==owner)choices.add(t);
        Consumer<Task> select=new Consumer<Task>() {
            boolean selected;
            public void accept(Task t) {
                if(selected)throw new IllegalStateException("Already selected");
                if(!choices.contains(t) || !pending.remove(t))throw new IllegalArgumentException("Invalid ability");
                selected=true;
                t.ability.resolve(new Runnable(){
                    boolean completed;
                    public void run(){
                        if(completed)throw new IllegalStateException("Ability already resolved");
                        completed=true;step(active,order,finished);
                    }
                });
            }
        };
        if(choices.size()==1)select.accept(choices.get(0));else order.choose(owner,Collections.unmodifiableList(choices),select);
    }
}
