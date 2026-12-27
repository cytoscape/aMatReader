package org.cytoscape.aMatReader.internal.util;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.cytoscape.aMatReader.internal.util.MatrixParser.MatrixParameters;
import org.junit.Test;

public class MatrixParserTest {

	/** Reads a matrix with the predicted parameters, as the import dialog does. */
	private static List<String> edges(String... lines) throws Exception {
		byte[] bytes = String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
		ResettableBufferedReader reader = new ResettableBufferedReader(new ByteArrayInputStream(bytes));
		MatrixParameters params = MatrixParser.predictParameters(reader);
		boolean removeColumnPrefix = !params.columnPrefix.isEmpty();
		MatrixParser parser = new MatrixParser(new MatrixParameters(params.delimiter, true, params.hasRowNames,
				params.hasColumnNames, false));
		parser.buildNetwork(reader);
		if (removeColumnPrefix)
			parser.removeColumnPrefix();

		List<String> edges = new ArrayList<>();
		for (Map.Entry<Integer, Map<Integer, Double>> row : parser.getEdges().entrySet())
			for (Map.Entry<Integer, Double> cell : row.getValue().entrySet())
				edges.add(parser.getRowName(row.getKey()) + " " + parser.getColumnName(cell.getKey()) + " " + cell.getValue());
		return edges;
	}

	@Test
	public void namesWithDifferentPrefixesAreKept() throws Exception {
		assertEquals(Arrays.asList("ENSG01.18 ENSG02.25 0.8", "ENSG01.18 ENSG03.19 0.3", "ENSG02.25 ENSG01.18 0.8",
				"ENSG03.19 ENSG01.18 0.3"),
				edges("\tENSG01.18\tENSG02.25\tENSG03.19",
						"ENSG01.18\t0\t0.8\t0.3",
						"ENSG02.25\t0.8\t0\t0",
						"ENSG03.19\t0.3\t0\t0"));
	}

	@Test
	public void prefixSharedByAllColumnsIsRemoved() throws Exception {
		assertEquals(Arrays.asList("A B.1 1.0", "B.1 A 2.0"),
				edges("\tsim.B.1\tsim.A", "A\t1\t0", "B.1\t0\t2"));
	}

	@Test
	public void headerWithoutCornerCell() throws Exception {
		assertEquals(Arrays.asList("A B 0.8", "A C 0.3", "B A 0.8", "C A 0.3"),
				edges("A\tB\tC", "A\t0\t0.8\t0.3", "B\t0.8\t0\t0", "C\t0.3\t0\t0"));
	}

	@Test
	public void headerWithCornerCell() throws Exception {
		List<String> expected = Arrays.asList("A B 0.8", "B A 0.8");
		assertEquals(expected, edges("\tA\tB", "A\t0\t0.8", "B\t0.8\t0"));
		assertEquals(expected, edges("Gene\tA\tB", "A\t0\t0.8", "B\t0.8\t0"));
		// a delimiter at the end of each row
		assertEquals(expected, edges("Gene\tA\tB", "A\t0\t0.8\t", "B\t0.8\t0\t"));
	}
}
