package org.cytoscape.aMatReader.internal.rest;

import java.util.ArrayList;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.cytoscape.ci.model.CIError;
import org.cytoscape.ci.model.CIResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Apps: aMatReader")
@Path("/aMatReader/v1/")
public interface AMatReaderResource {

	public static final String INVALID_FILE_CODE = "1";
	public static final String INVALID_PARAMETERS_CODE = "2";
	public static final String TASK_EXECUTION_ERROR_CODE = "3";

	static final String GENERIC_SWAGGER_NOTES = "Adjacency matrix files usually specify the node names in the first column and/or first row "
			+ '\n'
			+ "and all values are delimited by a tab, space, comma, or pipe '|'. This app only allows for integer/floating point values for easy parsing.";
	static final String IMPORT_NOTES = "Import a adjacency matrix file(s) as a new Cytoscape network. " + '\n';
	static final String EXTEND_NOTES = "Use adjacency matrix file(s) to add edge attributes to an existing Cytoscape network. "
			+ '\n';
	static final String PREDICT_NOTES = "Get the suggested parameters for a matrix file by peeking at the first two lines.  NOTE: The parser can not predict if the matrix represents an undirected network.";

	static final Logger logger = LoggerFactory.getLogger(AMatReaderResource.class);
	final static String resourceErrorRoot = "urn:cytoscape:ci:aMatReader-app:v1";

	@Schema(title = "aMatReader Response", description = "aMatReader new/updated nodes in Cytoscape")

	public static class AMatReaderResponse extends CIResponse<AMatReaderResult> {
		public AMatReaderResponse(Long suid, int newEdges, int updatedEdges) {
			this.data = new AMatReaderResult(suid, newEdges, updatedEdges);
			this.errors = new ArrayList<CIError>();
		}

		public void update(AMatReaderResponse resp) {
			data.newEdges += resp.data.newEdges;
			data.updatedEdges += resp.data.updatedEdges;
			data.suid = resp.data.suid;
		}
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	@Path("predictParameters")
	@Operation(summary = "Peek at a file to determine if row/column names exist, columns have prefixes.", description = PREDICT_NOTES, responses = { @ApiResponse(responseCode = "200", description = "Success") })
	@ApiResponses(value = {
			@ApiResponse(responseCode = "400", description = "Invalid or nonexistant file", content = @Content(schema = @Schema(implementation = CIResponse.class))) })
	public abstract Response aMatReaderPredict(
			@Parameter(description = "Adjacency matrix file path", required = true, schema = @Schema(defaultValue = "/path/to/matrix.adj")) @QueryParam("path") String path);

	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	@Path("import")
	@Operation(summary = "Import a new network from adjacency matrix file(s)", description = IMPORT_NOTES
			+ GENERIC_SWAGGER_NOTES, responses = { @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = AMatReaderResponse.class))) })
	@ApiResponses(value = {
			@ApiResponse(responseCode = "400", description = "Invalid or nonexistant file", content = @Content(schema = @Schema(implementation = CIResponse.class))),
			@ApiResponse(responseCode = "401", description = "Invalid parameters", content = @Content(schema = @Schema(implementation = CIResponse.class))), })
	public abstract Response aMatReader(
			@RequestBody(description = "Adjacency matrix import parameters", required = true) AMatReaderParameters aMatReaderParameters);

	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	@Path("extend/{networkSUID}")
	@Operation(summary = "Add an edge attribute column to an existing network from adjacency matrix file(s)", description = EXTEND_NOTES
			+ GENERIC_SWAGGER_NOTES, responses = { @ApiResponse(responseCode = "200", description = "Success", content = @Content(schema = @Schema(implementation = AMatReaderResponse.class))) })
	@ApiResponses(value = {
			@ApiResponse(responseCode = "400", description = "Invalid or nonexistant file", content = @Content(schema = @Schema(implementation = CIResponse.class))),
			@ApiResponse(responseCode = "401", description = "Invalid parameters", content = @Content(schema = @Schema(implementation = CIResponse.class))), })
	public abstract Response aMatReaderExtend(
			@Parameter(description = "Network SUID to extend") @PathParam("networkSUID") long networkSUID,
			@RequestBody(description = "Adjacency matrix import parameters", required = true) AMatReaderParameters aMatReaderParameters);
}
