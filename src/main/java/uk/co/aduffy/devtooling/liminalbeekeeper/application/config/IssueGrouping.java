package uk.co.aduffy.devtooling.liminalbeekeeper.application.config;

public enum IssueGrouping {

	NONE,
	EPIC,
	PROJECT,
	
	/** Indicates the a local configuration file should be utilised to detail the groupings of issues */
	CONFIG;
	
}
