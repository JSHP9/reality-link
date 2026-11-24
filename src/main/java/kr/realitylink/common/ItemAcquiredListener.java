package kr.realitylink.common;

@FunctionalInterface
public interface ItemAcquiredListener {
    boolean onItemAcquired(ItemType item);
}
