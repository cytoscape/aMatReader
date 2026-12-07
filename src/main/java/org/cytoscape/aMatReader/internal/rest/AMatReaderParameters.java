package org.cytoscape.aMatReader.internal.rest;

import org.cytoscape.aMatReader.internal.util.Delimiter;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Parameters for passing to AMatReaderTask
 * 
 * @author brettjsettle
 *
 */

@Schema(title = "Adjacency Matrix Reader", description = "Import adjacency matrices as Cytoscape networks")
public class AMatReaderParameters {
	@Schema(description = "Matrix file(s) to be imported", requiredMode = Schema.RequiredMode.REQUIRED)
	public String[] files;
	
	@Schema(description = "Delimiter", example = "TAB")
	public Delimiter delimiter = Delimiter.TAB;
	
	@Schema(description = "Treat as undirected", example = "false")
	public boolean undirected = false;
	
	@Schema(description = "Ignore zero values", example = "true")
	public boolean ignoreZeros = true;

	@Schema(description = "Interaction type", example = "interacts with")
	public String interactionName = "interacts with";
	
	@Schema(description = "Row names", example = "true")
	public boolean rowNames = true;
	
	@Schema(description = "Column names", example = "true")
	public boolean columnNames = true;

	@Schema(description = "Remove column prefix" + " " + "e.g. prefix.Node1, prefix.Node2, etc. (common in R matrices)", example = "true")
	public boolean removeColumnPrefix = false;
	
}
