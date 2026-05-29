package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import javax.swing.ListModel;
import javax.swing.event.ListDataListener;
import javax.swing.table.AbstractTableModel;

import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public abstract class ObservableTableModel<T> extends AbstractTableModel implements ListModel<T> {

	private static final long serialVersionUID = -9200182959805493770L;
	private transient ObservableList<T> items;

	public ObservableTableModel(ObservableList<T> items) {
		this.items = items;
		items.addListener(new ListChangeListener<T>() {
			@Override
			public void onChanged(Change<? extends T> c) {
				fireTableDataChanged();
			}
		});
	}

	 /**
     * Returns the index of the first occurrence of the specified element
     * in this list, or -1 if this list does not contain the element.
     * More formally, returns the lowest index <tt>i</tt> such that
     * <tt>(o==null&nbsp;?&nbsp;get(i)==null&nbsp;:&nbsp;o.equals(get(i)))</tt>,
     * or -1 if there is no such index.
     *
     * @param o element to search for
     * @return the index of the first occurrence of the specified element in
     *         this list, or -1 if this list does not contain the element
     * @throws ClassCastException if the type of the specified element
     *         is incompatible with this list
     *         (<a href="Collection.html#optional-restrictions">optional</a>)
     * @throws NullPointerException if the specified element is null and this
     *         list does not permit null elements
     *         (<a href="Collection.html#optional-restrictions">optional</a>)
     */
	public int findRow(T o) {
		return this.items.indexOf(o);
	}	
	
	@Override
	public int getRowCount() {
		return items.size();
	}
	
	public T getItem(int row) {
		return this.items.get(row);
	}
	
	public int getRow(T o) {
		return this.items.indexOf(o);
	}	

	
	@Override
	public int getSize() {
		return this.getRowCount();
	}

	@Override
	public T getElementAt(int index) {
		return this.getItem(index);
	}

	@Override
	public void addListDataListener(ListDataListener l) {
		this.listenerList.add(ListDataListener.class, l);
	}

	@Override
	public void removeListDataListener(ListDataListener l) {
		this.listenerList.remove(ListDataListener.class, l);
	}
	
	protected ObservableList<T> getItems() {
		return this.items;
	}
}
