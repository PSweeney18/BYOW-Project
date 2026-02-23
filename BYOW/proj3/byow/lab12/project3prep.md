# Project 3 Prep

**For tessellating hexagons, one of the hardest parts is figuring out where to place each hexagon/how to easily place hexagons on screen in an algorithmic way.
After looking at your own implementation, consider the implementation provided near the end of the lab.
How did your implementation differ from the given one? What lessons can be learned from it?**

Answer: I was struggling quite a lot, so mine is pretty much exactly the same as the video at the end. The main lessons
that I learned from it was that I need to think of several different ways to implement methods and programs. I come up
with solutions as soon as I read the problem and mindlessly begin coding, rather than taking a step back and contemplating
design choices.
-----

**Can you think of an analogy between the process of tessellating hexagons and randomly generating a world using rooms and hallways?
What is the hexagon and what is the tesselation on the Project 3 side?**

Answer: The main analogy would be that, even if random rooms and hallways will not be extremely cookie cutter as lining
up a bunch of hexagons, there is something similar in regards to cookie cutting room shapes and the way that they
build off of one another. The hexagon would likely the individual rooms be generated (albeit they will be randomized)
and the tesslation would likely be the hallways, that essentially connect all these seemingly random room generations.

-----
**If you were to start working on world generation, what kind of method would you think of writing first? 
Think back to the lab and the process used to eventually get to tessellating hexagons.**

Answer: The first thing that I would build would likely be a helper method that would randomly generate 
a bunch of random rooms. From there I could create maybe a graph problem, where I would connect them
by the hallways using a search algorithm

-----
**What distinguishes a hallway from a room? How are they similar?**

Answer: The main thing that distinguishes a hallway from a room is the purpose and complexity each one of them have.
Hallways, for the most part, serve as a way for a player to traverse to the next area. Rooms serve as a "content"
area which means that they have enemies, loots, chests, ect. Side note, THIS COURSE IS AMAZING!
