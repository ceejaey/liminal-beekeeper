package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.WorklogTimeFormat;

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
		addColumn("Logged", String.class, c -> WorklogTimeFormat.formatSeconds(c.getTotalSeconds()));
		addColumn("Entries", Integer.class, ContributorSummary::getEntryCount);
	}
}
