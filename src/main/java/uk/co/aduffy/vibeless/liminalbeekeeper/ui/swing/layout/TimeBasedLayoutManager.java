package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.layout;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.LayoutManager2;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;

public class TimeBasedLayoutManager implements LayoutManager, LayoutManager2 {

    private Range<Date> dateBounds;
    private Map<Component, Range<Date>> componentRanges = new HashMap<>();



    private int totalWidth = Integer.MIN_VALUE;
    private int dayWidth = 48;

    public TimeBasedLayoutManager() {

    }


    public void setDateBounds(Range<Date> dateBounds) {
        this.dateBounds = dateBounds;
    }

    /**
     * Not used by this class.
     *
     * @param name the name of the component
     * @param comp the component
     */
    public void addLayoutComponent(String name, Component comp) {
        invalidateLayout(comp.getParent());
    }

    /**
     * Not used by this class.
     *
     * @param comp the component
     */
    public void removeLayoutComponent(Component comp) {
        invalidateLayout(comp.getParent());
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'preferredLayoutSize'");
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'minimumLayoutSize'");
    }

    /**
     * Calculates the maximum size dimensions for the specified container,
     * given the components it contains.
     *
     * @see java.awt.Component#getMaximumSize
     * @see LayoutManager
     * @param  target the target container
     * @return the maximum size of the container
     */
    @Override
    public Dimension maximumLayoutSize(Container target) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'maximumLayoutSize'");
    }

    @Override
    public void layoutContainer(Container parent) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'layoutContainer'");
    }

    /**
     * Invalidates the layout, indicating that if the layout manager
     * has cached information it should be discarded.
     * @param  target the target container
     */
    @Override
    public void invalidateLayout(Container target) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'invalidateLayout'");
    }

    /**
     * Adds the specified component to the layout, using the specified
     * constraint object.
     * @param comp the component to be added
     * @param constraints  where/how the component is added to the layout.
     */
    @Override
    public void addLayoutComponent(Component comp, Object constraints) {
        if (constraints instanceof Range) {
            componentRanges.put(comp, (Range<Date>) constraints);
        } else {
            throw new IllegalArgumentException("Constraints must be a Range<Date>");
        }
    }

    /**
     * Returns the alignment along the x axis.  This specifies how
     * the component would like to be aligned relative to other
     * components.  The value should be a number between 0 and 1
     * where 0 represents alignment along the origin, 1 is aligned
     * the furthest away from the origin, 0.5 is centered, etc.
     *
     * @param  target the target container
     * @return the x-axis alignment preference
     */
    @Override
    public float getLayoutAlignmentX(Container target) {
        return 0;
    }

    /**
     * Returns the alignment along the y axis.  This specifies how
     * the component would like to be aligned relative to other
     * components.  The value should be a number between 0 and 1
     * where 0 represents alignment along the origin, 1 is aligned
     * the furthest away from the origin, 0.5 is centered, etc.
     *
     * @param  target the target container
     * @return the y-axis alignment preference
     */
    @Override
    public float getLayoutAlignmentY(Container target) {
        return 0.5f;
    }
    
}
