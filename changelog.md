# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- `GraphListeners.getSinkTime()`, the record of the events already known by a graph.

### Changed

- A graph now ignores the events of its own replay when they come back to it
  (`Replayable.Controller.replay()` on an `AbstractGraph`), as it already did
  for the events it emits itself. Before, these events were applied again: in
  strict mode this threw `IdAlreadyInUseException` (for example with a viewer in
  `GRAPH_IN_ANOTHER_THREAD` mode whose `ViewerPipe` was created before the
  viewer received the graph); in non-strict mode the attributes were set again
  and `attributeChanged` events were sent again to the graph's sinks. If you
  call `replay(String sourceId)` with your own source id, do not reuse that id
  for another source that sends events to the replayed graph.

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



 
