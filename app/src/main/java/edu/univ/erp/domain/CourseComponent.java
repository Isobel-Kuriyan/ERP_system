package edu.univ.erp.domain;

public class CourseComponent {
    private int componentId;
    private int sectionId;
    private String name;
    private int weight;

    public CourseComponent() {}

    public CourseComponent(String name, int weight) {
        this.name = name;
        this.weight = weight;
    }

    public int getComponentId() { return componentId; }
    public void setComponentId(int componentId) { this.componentId = componentId; }

    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }

    @Override
    public String toString() {
        return name + " (" + weight + "%)";
    }
}