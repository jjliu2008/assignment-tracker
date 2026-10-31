# Assignment Tracker

A planned Java command line application that helps college students keep track of assignments across multiple classes.

## Problem

As a college student, I have assignments across several classes, and checking each course page for deadlines gets repetitive. I want a simple assignment tracker where I can enter deadlines and see what is due next.

## Proposed solution

I will build a Java command line assignment tracker that lets users add assignments with due dates, view them in deadline order, and mark them as completed. It will save assignments to a file so they remain available after the program closes.

## Version 1.0: Minimum Viable Product

- Add an assignment with a title, class, and valid due date.
- View incomplete assignments in deadline order, with the earliest deadline first.
- Mark an assignment as completed so it no longer appears in the upcoming list.
- Save assignments and completion status to a local file and load them when the program starts.

The MVP is complete when a student can add assignments for multiple classes, close and reopen the program without losing them, see what is due next, and mark finished work as completed.

## Project planning

- [Design doc: MVP and tech stack](docs/design-doc.md)
- [Eisenhower Matrix (Markdown)](docs/eisenhower-matrix.md)
- [Eisenhower Matrix (PDF for submission)](docs/eisenhower-matrix.pdf)

The matrix includes the MVP, future improvements, work delegated to libraries, and features cut from scope. This repository currently contains the planning deliverable; implementation has not started.
