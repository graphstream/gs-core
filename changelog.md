# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **Java 11 or later is required** (GraphStream 2.0 runs on Java 8).
- **Files are read and written in UTF-8**, whatever the default charset of
  the JVM (file sources and sinks, style sheets). To use another encoding,
  pass your own `Reader` or `Writer` to the source or sink.
- `addEdge()`, `removeNode()` and `removeEdge()` throw
  `ElementNotFoundException` when given a node or edge that was already
  removed from the graph (#245, #109).
- A graph now ignores the events of its own replay when they come back to it
  (`Replayable.Controller.replay()` on an `AbstractGraph`), as it already did
  for the events it emits itself. Before, these events were applied again: in
  strict mode this threw `IdAlreadyInUseException` (for example with a viewer in
  `GRAPH_IN_ANOTHER_THREAD` mode whose `ViewerPipe` was created before the
  viewer received the graph); in non-strict mode the attributes were set again
  and `attributeChanged` events were sent again to the graph's sinks. If you
  call `replay(String sourceId)` with your own source id, do not reuse that id
  for another source that sends events to the replayed graph.
- `Node.getDegree()` is documented: a loop counts once (#379).
- `FileSinkDGS` writes a `Collection` attribute as a DGS array, read back as
  an `Object[]`. Before, it wrote the collection's `toString()`, read back as
  a `String` (#215).

### Added

- `Node.getLoopCount()`: the degree as defined in graph theory, where a loop
  counts twice, is `getDegree() + getLoopCount()` (#379).
- `Automatic-Module-Name: gs.core` in the jar manifest, for use with the Java
  module system.
- `GraphListeners.getSinkTime()`, the record of the events already known by a graph.
- The maximum length of labels (128 characters) can be changed with
  `StyleConstants.setMaxLabelLength(int)` or the system property
  `org.graphstream.ui.maxLabelLength`; zero or less removes it (#376).

### Fixed

- SVG export: the drawing was upside down and stretched, and
  `FileSinkUnstyledSVG` wrote an incomplete file (#378).
- Edges can be picked with the mouse anywhere along them, not only at their
  middle (#355).
- `Viewer.enableAutoLayout()` called a second time threw
  `IdAlreadyInUseException` (#209).
- Closing a view that was never shown threw `NullPointerException` (#150).
- A source (graph, pipe, file source...) stopped sending events to its sinks,
  without any message, once one of its sinks had thrown an exception.
- Setting `xy` on a node that had been moved with the mouse had no effect
  (gs-ui-swing#20).
- `attributeKeys()` always failed on a graph made with
  `Graphs.synchronizedGraph()` (#161).
- `ByteProxy.stop()` never returned, and an idle client used a full CPU core.
- `FileSinkGEXF` lost the direction of directed edges in graphs that mix
  directed and undirected edges (#145).
- The DOT parser rejected non-ASCII characters (#242).
- Reading GraphML threw `NumberFormatException` on element text (#363).
- Edges disappeared when zooming in, as soon as both their nodes were out of
  the view (#216).
- `Sprite.attributeKeys()` and `Sprite.getAttributeMap()` threw
  "not implemented" (#333).
- DOT parser: an edge that appeared twice in a file (`a -> b; a -> b;`) was
  lost, with all the following events of the file. It now gets a new id,
  `(a;b)'`.
- DOT parser: ports are accepted in edge statements (`1:s -> 2:n`, #327) and
  a port can have a compass point (`1:p:sw`).

## [2.0.0-beta] - 2019-11

### Added

- Normalize the mouse interaction between various implementations. 
 
## [2.0-alpha] - 2018-05

### Added

- Stub for new UI modules (Swing, JavaFX, Android...) 
- Java8+ Streams to iterate through nodes edges and so on. For instance, method `Stream<Node> nodes()` from interface `org.graphstream.graph.Structure` (superinterface of `Graph`) returns a stream of nodes.

### Changed

- Serious modification of the code base in order to use Java8 Stream in place of iterators. 

### Removed

- The basic swing viewer
- `<T extends Node> Iterator<T> getNodeIterator()` (and `Edge`) 
 and `eachEdge()` iterators from  `Structure` in favore of streams.
- `<T extends Node> Iterable<? extends T> getEachNode()` (and `Edge`) iterables from `Structure` in favore of streams.
- the `addAttribute()` method from `Element` as it was no more than a confusing alias for `setAttribute()`.



 
