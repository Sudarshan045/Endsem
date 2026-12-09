#include <iostream>
#include <string>
using namespace std;

int main()
{
    string data;
    int choice;

    cout << "Enter binary data: ";
    cin >> data;

    for (char bit : data)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid input. Enter only 0s and 1s.\n";
            return 1;
        }
    }

    cout << "\n1. Unipolar NRZ";
    cout << "\n2. Polar NRZ-L";
    cout << "\n3. NRZ Inverted (NRZ-I)";
    cout << "\n4. Bipolar Encoding";
    cout << "\n5. Manchester";
    cout << "\n6. Differential Manchester";
    cout << "\nEnter choice: ";
    cin >> choice;

    cout << "\nEncoded Output:\n";

    switch (choice)
    {
        case 1: // Unipolar NRZ
            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '1')
                    cout << "`````";
                else
                    cout << "_____";
            }
            break;

        case 2: // Polar NRZ-L
            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '1')
                    cout << "`````";
                else
                    cout << "_____";
            }
            break;

        case 3: // NRZ-I
        {
            int level = 1;

            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '1')
                    level = -level;

                if (level == 1)
                    cout << "`````";
                else
                    cout << "_____";
            }
            break;
        }

        case 4: // Bipolar AMI
        {
            int level = -1;

            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '0')
                {
                    cout << "_____";
                }
                else
                {
                    level = -level;

                    if (level == 1)
                        cout << "`````";
                    else
                        cout << "_____";
                }
            }
            break;
        }

        case 5: // Manchester
            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '1')
                    cout << "_____ |`````";
                else
                    cout << "`````| _____";
            }
            break;

        case 6: // Differential Manchester
        {
            int high = 1;

            for (int i = 0; i < data.length(); i++)
            {
                if (data[i] == '0')
                    high = !high;

                if (high)
                    cout << "`````|_____";
                else
                    cout << "_____|`````";

                high = !high;
            }
            break;
        }

        default:
            cout << "Invalid choice.";
            return 1;
    }

    cout << '\n';
    return 0;
}