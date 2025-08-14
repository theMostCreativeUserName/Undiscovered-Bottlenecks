package edu.hm.severin.thesis.repo.database

interface ICSVConverter: IRepoService {
    fun compToCsv()
    fun testingToCSV()
}