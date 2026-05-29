package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;


import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public class GenericModel<E> extends ObservableTableModel<E> {

	private static final long serialVersionUID = -6114961179055222109L;

	protected transient ObservableList<ModelColumn> columns = FXCollections.observableArrayList();

	public GenericModel() {
		this(FXCollections.observableArrayList());
	}
	
	public GenericModel(ObservableList<E> items) {
		super(items);
		this.defineColumns();
		this.columns.addListener(new ListChangeListener<>() {
			@Override
			public void onChanged(Change<? extends ModelColumn> c) {
				fireTableStructureChanged();
			}
		});

	}

	public List<String> getDefaultColumns() {
		return this.columns.stream()
							.filter(ModelColumn::isDefaultVisible)
							.map(ModelColumn::getName)
							.collect(Collectors.toList());
	}
	
	/**
	 * Defines the default columns which should exist
	 */
	protected void defineColumns() {
		// For a basic generic model it's always empty be default, this method
		// is really here for subclasses to define things before table notifications
		// kick in
	}

	public boolean containsColumn(String title) {
		return this.findColumn(title) != -1;
	}
	
	@Override
	public String getColumnName(int column) {
		if (column >= 0 && column < getColumnCount()) {
			return this.columns.get(column).getName();
		}
		return super.getColumnName(column);
	}

	@Override
	public Class<?> getColumnClass(int columnIndex) {
		if (columnIndex >= 0 && columnIndex < getColumnCount()) {
			return this.columns.get(columnIndex).getColumnClass();
		}
		return super.getColumnClass(columnIndex);
	}

	public <T> void addColumn(String column, Class<T> clazz, Function<E, T> mapper) {
		this.addColumn(column, clazz, mapper, true);
	}

	public <T> void addColumn(String column, Class<T> clazz, Function<E, T> mapper, boolean isDefault) {
		this.columns.add(build(column, clazz, mapper, isDefault));
	}

	

	public <T> void addColumn(String column, Class<T> clazz, Function<E, T> mapper, boolean isDefault, int index) {
		this.columns.add(index, build(column, clazz, mapper, isDefault));
	}
	
	@Override
	public int getColumnCount() {
		return columns.size();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		E row = this.getItem(rowIndex);
		Object o = null;
		if (row != null && columnIndex < getColumnCount()) {
			ModelColumn modelColumn = columns.get(columnIndex);
			o = modelColumn.getMapper().apply(row);
		}
		return o;
	}

	class ModelColumn {
		private String name;
		private Class<?> columnClass;
		private Function<E, ?> mapper;
		private boolean defaultVisible;
		private TableEditor<E, ?> editor;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public Class<?> getColumnClass() {
			return columnClass;
		}

		public void setColumnClass(Class<?> columnClass) {
			this.columnClass = columnClass;
		}

		public Function<E, ?> getMapper() {
			return mapper;
		}

		public void setMapper(Function<E, ?> mapper) {
			this.mapper = mapper;
		}

		public boolean isDefaultVisible() {
			return defaultVisible;
		}

		public void setDefaultVisible(boolean defaultVisible) {
			this.defaultVisible = defaultVisible;
		}

		public TableEditor<E, ?> getEditor() {
			return editor;
		}

		public void setEditor(TableEditor<E, ?> editor) {
			this.editor = editor;
		}
		
		
	}

	private <T> ModelColumn build(String column, Class<T> clazz, Function<E, T> mapper, boolean isDefault) {
		ModelColumn col = new ModelColumn();
		col.setName(column);
		col.setColumnClass(clazz);
		col.setMapper(mapper);
		col.setDefaultVisible(isDefault);
		return col;
	}
	
	public void removeColumn(String columnTitle) {
		ModelColumn col = this.getColumn(columnTitle);
		if (col != null) {
			this.columns.remove(col);
		}		
	}

	public GenericModel<E>.ModelColumn getColumn(String columnTitle) {
		for (ModelColumn column: this.columns) {
			if (column.getName().equals(columnTitle)) {
				return column;
			}
		}
		return null;
	}
	

	public static interface TableEditor<T, E> {
		public boolean apply(T item, Object aValue);
	}
	
	public void setEditor(String columnTitle, TableEditor<E, ?> editor) {
		GenericModel<E>.ModelColumn column = this.getColumn(columnTitle);
		if (column != null) {
			column.setEditor(editor);
		}
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex) {
		GenericModel<E>.ModelColumn col = this.getColumn(getColumnName(columnIndex));
		return (col != null && col.getEditor() != null);
	}

	@Override
	public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		super.setValueAt(aValue, rowIndex, columnIndex);
		GenericModel<E>.ModelColumn column = this.getColumn(getColumnName(columnIndex));
		if (column != null) {
			TableEditor<E, ?> editor = column.getEditor();
			if(editor != null) {
				boolean changeEvent = editor.apply(getItem(rowIndex), aValue);
				if (changeEvent) {
					this.fireTableCellUpdated(rowIndex, columnIndex);
				}
			}
		}
	}
	
	
	

}