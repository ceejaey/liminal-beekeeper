package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.JTree;
import javax.swing.ListCellRenderer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreeNode;

/**
 * Component which is capable of providing render support for multiple swing components.
 * @author Andrew Duffy
 *
 */
public abstract class GenericRenderer implements ListCellRenderer<Object>, TreeCellRenderer, TableCellRenderer {

	public GenericRenderer() {
	}
	
	private DefaultListCellRenderer listRenderer = new DefaultListCellRenderer();
	private DefaultTreeCellRenderer treeRenderer = new DefaultTreeCellRenderer();
	private DefaultTableCellRenderer tableRenderer = new DefaultTableCellRenderer();
	
	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
		Component cell = tableRenderer.getTableCellRendererComponent(table, getValue(value), isSelected, hasFocus, row, column);
		if (cell instanceof JLabel) {
			((JLabel)cell).setIcon(getIcon(value));
		}
		if (cell instanceof JComponent) {
			((JComponent)cell).setFont(table.getFont());
		}
		table.setToolTipText(getTooltip(value));
		return cell;
	}

	@Override
	public Component getListCellRendererComponent(JList<? extends Object> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
		Component cell = listRenderer.getListCellRendererComponent(list, getValue(value), index, isSelected, cellHasFocus);
		if (cell instanceof JLabel) {
			((JLabel)cell).setIcon(getIcon(value));
		}
		if (cell instanceof JComponent) {
			((JComponent)cell).setFont(list.getFont());
		}
		list.setToolTipText(getTooltip(value));
		return cell;
	}
	
	@Override
	public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
			boolean leaf, int row, boolean hasFocus) {
		Component cell = treeRenderer.getTreeCellRendererComponent(tree, getValue(value), sel, expanded, leaf, row, hasFocus);
		if (cell instanceof JLabel) {
			((JLabel)cell).setIcon(getIcon(value));
		}
		if (cell instanceof JComponent) {
			((JComponent)cell).setFont(tree.getFont());
		}
		tree.setToolTipText(getTooltip(value));
		return cell;
	}

	public abstract Object getValue(Object value);
	
	public Icon getIcon(Object value) {
		if (value instanceof TreeNode && !((TreeNode) value).isLeaf()) {
				return UIManager.getIcon("Tree.openIcon");
		}
		return null;
	}

	public String getTooltip(Object arg1) {
		return null;
	}
	
}
