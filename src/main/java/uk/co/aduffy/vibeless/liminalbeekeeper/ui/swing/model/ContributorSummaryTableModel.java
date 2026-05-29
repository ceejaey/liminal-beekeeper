package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ContributorSummaryTableModel extends GenericModel<ContributorSummary> {

	private static final long serialVersionUID = 1L;

	public ContributorSummaryTableModel() {
		super(FXCollections.observableArrayList());
	}

	public ContributorSummaryTableModel(ObservableList<ContributorSummary> contributors) {
		super(contributors);
	}

	@Override
	protected void defineColumns() {
		addColumn("Name", String.class, ContributorSummary::getDisplayName);
		addColumn("Roles", String.class, ContributorSummary::getRolesLabel);
		addColumn("Logged", String.class, c -> formatSeconds(c.getTotalSeconds()));
		addColumn("Entries", Integer.class, ContributorSummary::getEntryCount);
	}

	static String formatSeconds(long seconds) {
		long hours = seconds / 3600;
		long minutes = (seconds % 3600) / 60;
		if (seconds == 0) {
			return "—";
		}
		if (hours > 0) {
			return hours + "h " + minutes + "m";
		}
		return minutes + "m";
	}
}
