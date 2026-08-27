package org.example.Entity;


import jakarta.persistence.*;

@Entity
@Table(name="BTS_Node_Data")
public class BstNode {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "Node_Value")
    private int value;

    @OneToOne
    @JoinColumn(name = "leftNode_Id")
    private BstNode left_value;

   @OneToOne
   @JoinColumn(name = "rightNode_Id")
    private BstNode right_value;

    public BstNode() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public BstNode getLeft_value() {
        return left_value;
    }

    public void setLeft_value(BstNode left_value) {
        this.left_value = left_value;
    }

    public BstNode getRight_value() {
        return right_value;
    }

    public void setRight_value(BstNode right_value) {
        this.right_value = right_value;
    }
}
